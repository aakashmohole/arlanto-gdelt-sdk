package org.arlanto.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@ComponentScan("org.arlanto")
@EnableTransactionManagement
@Import(DatabaseConfig.class)
public class AppConfig {

}
