FROM apache/rocketmq:5.3.2
EXPOSE 10911 10909

RUN mkdir -p /home/rocketmq/conf && \
    echo "brokerIP1=ubuntu3" > /home/rocketmq/conf/broker.conf && \
    echo "autoCreateTopicEnable=true" >> /home/rocketmq/conf/broker.conf && \
    echo "enableTransaction=true" >> /home/rocketmq/conf/broker.conf && \
    echo "brokerName=broker-a" >> /home/rocketmq/conf/broker.conf && \
    echo "transactionTimerProducerGroup=pay-group" >> /home/rocketmq/conf/broker.conf && \
    echo "producerGroup=pay-group" >> /home/rocketmq/conf/broker.conf

CMD ["sh","-c","sh mqbroker -c /home/rocketmq/conf/broker.conf"]