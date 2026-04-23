package com.example.JavaSpringWallet;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LiquibaseMigrationConfigTest {

    @Test
    void shouldPointToLiquibaseMasterChangelogInApplicationConfig() throws Exception {
        String applicationYaml = readClasspathFile("application.yml");

        assertTrue(applicationYaml.contains("spring:"));
        assertTrue(applicationYaml.contains("liquibase:"));
        assertTrue(applicationYaml.contains("change-log: classpath:db/changelog/db.changelog-master.yaml"));
    }

    @Test
    void shouldIncludeInitialWalletMigrationInMasterChangelog() throws Exception {
        String masterChangelog = readClasspathFile("db/changelog/db.changelog-master.yaml");

        assertTrue(masterChangelog.contains("db/changelog/changes/001-create-wallets.yaml"));
    }

    private String readClasspathFile(String path) throws Exception {
        ClassPathResource resource = new ClassPathResource(path);
        byte[] bytes = resource.getInputStream().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
