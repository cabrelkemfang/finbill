package io.growtogether.com.infrastructure.adapter.mysql.configuration;

import io.growtogether.com.infrastructure.adapter.mysql.entity.ClientJpaEntity;
import io.growtogether.com.infrastructure.adapter.mysql.jpaRepository.MysqlClientRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackageClasses = {MysqlClientRepository.class})
@EntityScan(basePackageClasses = ClientJpaEntity.class)
@ComponentScan(basePackages = {
        "io.growtogether.com.infrastructure.adapter.mysql.mapper",
        "io.growtogether.com.infrastructure.adapter.mysql.service"})
public class MysqlAdapterConfig {

}
