package com.ms.batch.config.import_csv;
import com.ms.batch.processor.ContactProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;



@Configuration
@RequiredArgsConstructor
public class BatchConfig {

    @Bean
    public AsyncTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);                                        // Minimum threads always running
        executor.setMaxPoolSize(4);                                         // Maximum threads allowed if load increases
        executor.setQueueCapacity(2000);                                     // How many chunks can wait in queue before new threads are created
        executor.setThreadNamePrefix("batch-thread-");                      // Thread names in logs
        executor.initialize();                                              // Initializes the thread pool
        return executor;
    }

    @Bean
    public ContactProcessor contactProcessor(){
        return new ContactProcessor();
    }
}