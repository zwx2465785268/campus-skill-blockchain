    package com.campus.skill.config;

    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.hyperledger.fabric.gateway.Contract;
    import org.hyperledger.fabric.gateway.Gateway;
    import org.hyperledger.fabric.gateway.Network;
    import org.hyperledger.fabric.gateway.Wallet;
    import org.hyperledger.fabric.gateway.Wallets;
    import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;
    import org.springframework.core.io.ResourceLoader;
    import org.springframework.util.ResourceUtils;

    import java.io.File;
    import java.nio.file.Path;

    @Slf4j
    @Configuration
    @RequiredArgsConstructor
    @ConditionalOnProperty(name = "fabric.enabled", havingValue = "true")
    public class FabricGatewayConfig {

        private final FabricProperties fabricProperties;
        private final ResourceLoader resourceLoader;

        @Bean
        public Wallet fabricWallet() throws Exception {
            File walletDir = new File(fabricProperties.getWalletPath());
            if (!walletDir.exists()) {
                walletDir.mkdirs();
            }
            log.info("Fabric Wallet 路径: {}", walletDir.getAbsolutePath());
            return Wallets.newFileSystemWallet(walletDir.toPath());
        }

        @Bean
        public Gateway fabricGateway(Wallet wallet) throws Exception {
            Path configPath = resolvePath(fabricProperties.getConnectionProfilePath());
            log.info("Fabric 连接配置文件: {}", configPath);

            Gateway.Builder builder = Gateway.createBuilder()
                    .identity(wallet, fabricProperties.getIdentity())
                    .networkConfig(configPath)
                    .discovery(false);

            Gateway gateway = builder.connect();
            log.info("Fabric Gateway 连接成功 - 通道: {}, 链码: {}",
                    fabricProperties.getChannelName(), fabricProperties.getChaincodeName());
            return gateway;
        }

        @Bean
        public Network fabricNetwork(Gateway gateway) {
            return gateway.getNetwork(fabricProperties.getChannelName());
        }

        @Bean
        public Contract fabricContract(Network network) {
            return network.getContract(fabricProperties.getChaincodeName());
        }

        private Path resolvePath(String path) throws Exception {
            if (path.startsWith("classpath:")) {
                String classpathLocation = path.substring("classpath:".length());
                return resourceLoader.getResource(ResourceUtils.CLASSPATH_URL_PREFIX + classpathLocation)
                        .getFile().toPath();
            }
            return Path.of(path);
        }
    }
