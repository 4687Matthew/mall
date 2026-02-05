FROM apacherocketmq/rocketmq-dashboard:latest
EXPOSE 8080
ENV JAVA_OPTS="-Drocketmq.namesrv.addr=rocketmq-namesrv:9876 -Dcom.rocketmq.sendMessageWithVIPChannel=false"