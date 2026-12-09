package hotelbooking.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {
    @Bean @Primary @ConfigurationProperties("hotel.datasource.primary")
    public DataSourceProperties primaryProperties() { return new DataSourceProperties(); }
    @Bean @Primary @ConfigurationProperties("hotel.datasource.primary.hikari")
    public HikariDataSource primaryDataSource(@Qualifier("primaryProperties") DataSourceProperties p) {
        return p.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }
    @Bean @ConfigurationProperties("hotel.datasource.replica")
    public DataSourceProperties replicaProperties() { return new DataSourceProperties(); }
    @Bean @ConfigurationProperties("hotel.datasource.replica.hikari")
    public HikariDataSource replicaDataSource(@Qualifier("replicaProperties") DataSourceProperties p) {
        return p.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }
    @Bean @ConfigurationProperties("hotel.datasource.payments")
    public DataSourceProperties paymentsProperties() { return new DataSourceProperties(); }
    @Bean @ConfigurationProperties("hotel.datasource.payments.hikari")
    public HikariDataSource paymentsDataSource(@Qualifier("paymentsProperties") DataSourceProperties p) {
        return p.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }
    @Bean @Primary public JdbcTemplate jdbcTemplate(@Qualifier("primaryDataSource") DataSource ds) { return new JdbcTemplate(ds); }
    @Bean public JdbcTemplate replicaJdbcTemplate(@Qualifier("replicaDataSource") DataSource ds) { return new JdbcTemplate(ds); }
    @Bean public JdbcTemplate paymentsJdbcTemplate(@Qualifier("paymentsDataSource") DataSource ds) { return new JdbcTemplate(ds); }
    @Bean @Primary public PlatformTransactionManager transactionManager(@Qualifier("primaryDataSource") DataSource ds) {
        return new DataSourceTransactionManager(ds);
    }
    @Bean public PlatformTransactionManager paymentsTransactionManager(@Qualifier("paymentsDataSource") DataSource ds) {
        return new DataSourceTransactionManager(ds);
    }
}
