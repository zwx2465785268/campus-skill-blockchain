#!/bin/bash
# Fabric 钱包身份注册脚本
# 在 Fabric 网络部署完成后执行，为后端创建 appUser 身份

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
DEPLOY_DIR="$SCRIPT_DIR"
BINARY_DIR="$DEPLOY_DIR/bin"

export PATH="$BINARY_DIR:$PATH"
export FABRIC_CFG_PATH="$DEPLOY_DIR"
export CORE_PEER_LOCALMSPID=Org1MSP
export CORE_PEER_MSPCONFIGPATH="$DEPLOY_DIR/organizations/peerOrganizations/org1.example.com/users/Admin@org1.example.com/msp"
export CORE_PEER_ADDRESS=localhost:7051
export CORE_PEER_TLS_ENABLED=false

echo "===== 注册 appUser 身份 ====="

# 1. 用 CA 管理员注册 appUser
fabric-ca-client register \
    --caname ca-org1 \
    --id.name appUser \
    --id.secret appUserpw \
    --id.type client \
    --id.affiliation org1.department1 \
    -u http://localhost:7054 2>/dev/null && \
    echo "appUser 注册成功" || echo "appUser 可能已存在，继续..."

# 2. 用 appUser 身份向 CA 获取证书
fabric-ca-client enroll \
    -u http://appUser:appUserpw@localhost:7054 \
    --caname ca-org1 \
    -M "$DEPLOY_DIR/wallet/appUser" 2>/dev/null && \
    echo "appUser 证书获取成功" || echo "appUser 证书获取失败（可能已存在）"

# 3. 复制到后端 wallet 目录
mkdir -p "$SCRIPT_DIR/../backend/wallet"
cp -r "$DEPLOY_DIR/wallet/appUser" "$SCRIPT_DIR/../backend/wallet/appUser" 2>/dev/null || true

echo ""
echo "===== 身份注册完成! ====="
echo "钱包位置: $SCRIPT_DIR/../backend/wallet/appUser"
echo "Identity: appUser"
echo ""

# 4. 测试链码调用
echo "===== 测试链码调用 ====="
peer chaincode invoke \
    -o localhost:7050 \
    -C mychannel \
    -n campus-skill \
    -c '{"function":"QueryUserCredit","Args":["test-user"]}' 2>/dev/null && \
    echo "链码调用测试通过!" || echo "链码调用测试未通过（需等链码就绪后重试）"
