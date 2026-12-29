package com.example.inventory.chapter09.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 스프링은 빈을 감싼 프록시에서 트랜잭션을 시작한다. 같은 객체 안의 호출은 프록시를 거치지 않는다. */
@Tag("integration")
@SpringJUnitConfig(SelfInvocationTest.TestConfig.class)
class SelfInvocationTest {

    @Autowired
    private Restocking restocking;

    @Autowired
    private RestockingFacade facade;

    @Test
    void 밖에서_호출하면_트랜잭션이_시작된다() {
        assertThat(restocking.save()).isTrue();
    }

    @Test
    void 같은_클래스_안에서_호출하면_트랜잭션이_시작되지_않는다() {
        assertThat(restocking.callSaveInside()).isFalse();
    }

    @Test
    void 해결_1_다른_빈으로_나누면_시작된다() {
        assertThat(facade.callSaveOfAnotherBean()).isTrue();
    }

    @Test
    void 해결_2_TransactionTemplate으로_범위를_직접_정하면_시작된다() {
        assertThat(restocking.callSaveInTemplate()).isTrue();
    }

    /** 각 메서드는 save가 실행되는 순간 트랜잭션이 있었는지를 돌려준다. */
    static class Restocking {

        private final TransactionTemplate transactionTemplate;

        Restocking(PlatformTransactionManager transactionManager) {
            this.transactionTemplate = new TransactionTemplate(transactionManager);
        }

        @Transactional
        public boolean save() {
            return TransactionSynchronizationManager.isActualTransactionActive();
        }

        public boolean callSaveInside() {
            return save();
        }

        public boolean callSaveInTemplate() {
            return transactionTemplate.execute(status -> save());
        }
    }

    static class RestockingFacade {

        private final Restocking restocking;

        RestockingFacade(Restocking restocking) {
            this.restocking = restocking;
        }

        boolean callSaveOfAnotherBean() {
            return restocking.save();
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableTransactionManagement
    @Import({Restocking.class, RestockingFacade.class})
    static class TestConfig {

        /** DB 없이 트랜잭션의 시작과 끝만 흉내 낸다. */
        @Bean
        PlatformTransactionManager transactionManager() {
            return new AbstractPlatformTransactionManager() {
                @Override
                protected Object doGetTransaction() {
                    return new Object();
                }

                @Override
                protected void doBegin(Object transaction, TransactionDefinition definition) {
                }

                @Override
                protected void doCommit(DefaultTransactionStatus status) {
                }

                @Override
                protected void doRollback(DefaultTransactionStatus status) {
                }
            };
        }
    }
}
