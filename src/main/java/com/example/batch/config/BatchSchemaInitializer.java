package com.example.batch.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.*;

import javax.sql.DataSource;

@Configuration
public class BatchSchemaInitializer {

    @Bean
    public DataSourceInitializer batchInit(@Qualifier("batchDataSource") DataSource batchDataSource) {
        ResourceDatabasePopulator pop = new ResourceDatabasePopulator();
        pop.addScript(new ClassPathResource("org/springframework/batch/core/schema-h2.sql"));
        pop.setContinueOnError(false); // opcional: true ignora erros de tabela existente

        DataSourceInitializer init = new DataSourceInitializer();
        init.setDataSource(batchDataSource);
        init.setDatabasePopulator(pop);
        return init;
    }
}
