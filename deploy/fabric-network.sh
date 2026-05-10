#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
DEPLOY_DIR="$SCRIPT_DIR"
CHAINCODE_DIR="$HOME/campus/chaincode"
FABRIC_VERSION="2.5.4"

echo "===== 校园技能认证平台 - Fabric 网络部署 ====="

if ! docker ps &>/dev/null; then
    echo "Docker 未运行"
    exit 1
fi

BINARY_DIR="$DEPLOY_DIR/bin"
mkdir -p "$BINARY_DIR"

if [ ! -f "$BINARY_DIR/peer" ]; then
    echo "[1] 下载 Fabric 二进制和镜像..."
    cd "$DEPLOY_DIR"
    curl -sSL https://raw.githubusercontent.com/hyperledger/fabric/main/scripts/install-fabric.sh -o install-fabric.sh
    chmod +x install-fabric.sh
    ./install-fabric.sh --fabric-version "$FABRIC_VERSION" binary docker
    rm -f install-fabric.sh
fi
export PATH="$BINARY_DIR:$PATH"

echo "[2] 生成证书..."
if [ ! -d "$DEPLOY_DIR/organizations" ]; then
    cryptogen generate --config="$DEPLOY_DIR/crypto-config.yaml" --output="$DEPLOY_DIR/organizations"
fi

echo "[3] 生成创世区块..."

export FABRIC_CFG_PATH="$DEPLOY_DIR"
mkdir -p "$DEPLOY_DIR/channel-artifacts"

if [ ! -f "$DEPLOY_DIR/channel-artifacts/genesis.block" ]; then
    configtxgen -profile SampleDevModeSolo -channelID system-channel -outputBlock "$DEPLOY_DIR/channel-artifacts/genesis.block"
fi

if [ ! -f "$DEPLOY_DIR/channel-artifacts/mychannel.tx" ]; then
    configtxgen -profile OneOrgChannel -channelID mychannel -outputCreateChannelTx "$DEPLOY_DIR/channel-artifacts/mychannel.tx"
fi

mkdir -p "$DEPLOY_DIR/system-genesis-block"
cp -f "$DEPLOY_DIR/channel-artifacts/genesis.block" "$DEPLOY_DIR/system-genesis-block/genesis.block"

echo "[4] 启动网络容器..."
docker compose -f "$DEPLOY_DIR/docker-compose.yaml" down 2>/dev/null || true
docker compose -f "$DEPLOY_DIR/docker-compose.yaml" up -d
sleep 5
docker ps --format "table {{.Names}}\t{{.Status}}"

echo "[5] 创建通道..."

export FABRIC_CFG_PATH="$DEPLOY_DIR/config"
export CORE_PEER_LOCALMSPID=Org1MSP
export CORE_PEER_MSPCONFIGPATH="$DEPLOY_DIR/organizations/peerOrganizations/org1.example.com/users/Admin@org1.example.com/msp"
export CORE_PEER_ADDRESS=localhost:7051
export CORE_PEER_TLS_ENABLED=false

if [ ! -f "$DEPLOY_DIR/mychannel.block" ]; then
    peer channel create -o localhost:7050 -c mychannel -f "$DEPLOY_DIR/channel-artifacts/mychannel.tx" --outputBlock "$DEPLOY_DIR/mychannel.block"
fi

echo "[6] Peer 加入通道..."
peer channel join -b "$DEPLOY_DIR/mychannel.block"

echo "[7] 安装链码..."
cd "$CHAINCODE_DIR"
go mod tidy 2>/dev/null || true
peer lifecycle chaincode package campus-skill.tar.gz --path "$CHAINCODE_DIR" --lang golang --label campus-skill_1.0
peer lifecycle chaincode install "$CHAINCODE_DIR/campus-skill.tar.gz"

echo "[8] 审批和提交链码..."
CC_PACKAGE_ID=$(peer lifecycle chaincode queryinstalled | grep campus-skill_1.0 | awk '{print $3}' | sed 's/,//')
echo "Package ID: $CC_PACKAGE_ID"

peer lifecycle chaincode approveformyorg -o localhost:7050 --channelID mychannel --name campus-skill --version 1.0 --package-id "$CC_PACKAGE_ID" --sequence 1
peer lifecycle chaincode commit -o localhost:7050 --channelID mychannel --name campus-skill --version 1.0 --sequence 1

sleep 3
echo "[9] 验证链码..."
peer chaincode query -o localhost:7050 -C mychannel -n campus-skill -c '{"function":"QueryUserCredit","Args":["test"]}' 2>/dev/null && echo "链码验证通过!" || echo "(首次查询正常)"

echo ""
echo "===== 部署完成! ====="
echo "Peer: localhost:7051  链码: campus-skill  通道: mychannel"
