package br.com.pixmanager.spigateway.shared.messaging;

import br.com.pixmanager.spigateway.shared.exception.BusinessException;
import org.springframework.core.annotation.AliasFor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.serializer.DeserializationException;
import org.springframework.retry.annotation.Backoff;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Mesma política do ms-pix-manager: negócio/poison ⇒ DLT direta; técnica ⇒ retry com backoff + jitter. */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@KafkaListener
@RetryableTopic(attempts = "${pix.kafka.retry.attempts:4}", numPartitions = "${pix.kafka.retry.partitions:12}",
        backoff = @Backoff(delayExpression = "${pix.kafka.retry.delay-ms:5000}",
                multiplierExpression = "${pix.kafka.retry.multiplier:6}",
                maxDelayExpression = "${pix.kafka.retry.max-delay-ms:180000}", random = true),
        exclude = {BusinessException.class, DeserializationException.class},
        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
        retryTopicSuffix = "-ms-spi-gateway-retry", dltTopicSuffix = "-ms-spi-gateway.dlt",
        autoCreateTopics = "${pix.kafka.auto-create-retry-topics:false}")
public @interface PixKafkaListener {

    @AliasFor(annotation = KafkaListener.class, attribute = "topics")
    String topic();

    @AliasFor(annotation = KafkaListener.class, attribute = "groupId")
    String group();
}
