package sadnex.is.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement(proxyTargetClass = true, order = PersistenceConfig.TRANSACTION_ORDER)
public class PersistenceConfig {
    public static final int TRANSACTION_ORDER = 0;
}
