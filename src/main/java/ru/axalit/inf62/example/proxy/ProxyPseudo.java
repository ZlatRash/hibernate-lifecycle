package ru.axalit.inf62.example.proxy;

import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;

public class ProxyPseudo {
    private TxManager txManager;
    private final String transactionDefinition = "<Transaction@12345>";
    private final Object target = new Object();

    @Transactional()
    public Object invoke(Method method, Object[] args) throws Throwable {
        TransactionStatus txStatus = txManager.getTransaction(transactionDefinition);
        try {
            Object result = method.invoke(target, args);
            txManager.commit(txStatus);

            return result;
        } catch (RuntimeException | Error ex) {
            txManager.rollback(txStatus);

            throw ex;
        }
    }

    class TxManager {
        public TransactionStatus getTransaction(String transactionDefinition) {
            return null;
        }

        public void commit(TransactionStatus txStatus) {
        }

        public void rollback(TransactionStatus txStatus) {
        }
    }
}
