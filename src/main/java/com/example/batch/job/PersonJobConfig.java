package com.example.batch.job;

import com.example.batch.model.Person;
import com.example.batch.repo.PersonRepository;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.*;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.*;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Arrays;

@Configuration
public class PersonJobConfig {

    @Bean
    public Step insertStep(JobRepository repo,
                           @Qualifier("appTransactionManager") PlatformTransactionManager tx,
                           PersonRepository personRepo){

        return new StepBuilder("insertStep",repo)
                .tasklet((c, cc)->{
                    personRepo.saveAll(Arrays.asList(
                            new Person(null,"Alice",30),
                            new Person(null,"Bob",25),
                            new Person(null,"Charlie",40)
                    ));
                    System.out.println("✔ Inserido no SQL Server");
                    return RepeatStatus.FINISHED;
                },tx)
                .build();
    }

    @Bean
    public Step readStep(JobRepository repo,
                         @Qualifier("appTransactionManager") PlatformTransactionManager tx,
                         @Qualifier("appEntityManagerFactory") EntityManagerFactory emf){

        JpaPagingItemReader<Person> reader =
                new JpaPagingItemReaderBuilder<Person>()
                        .name("reader")
                        .entityManagerFactory(emf)
                        .queryString("SELECT p FROM Person p")
                        .pageSize(10)
                        .build();

        ItemWriter<Person> writer = list -> {
            System.out.println("📄 Pessoas lidas do SQL Server:");
            list.forEach(p -> System.out.println(p.getId()+" | "+p.getName()+" | "+p.getAge()));
        };

        return new StepBuilder("readStep",repo)
                .<Person,Person>chunk(10,tx)
                .reader(reader)
                .writer(writer)
                .build();
    }

    @Bean
    public Job personJob(JobRepository repo, Step insertStep, Step readStep){
        return new JobBuilder("personJob",repo)
                .incrementer(new RunIdIncrementer())
                .start(insertStep)
                .next(readStep)
                .build();
    }
}
