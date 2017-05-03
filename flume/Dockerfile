FROM registry.pulp.devops.mnscorp.net/infrastructure/flume:1.6.0

ADD flume-config.conf /opt/flume/flume-config.conf
ADD .bindings /opt/flume/.bindings



EXPOSE 1234

WORKDIR /opt/flume

ENTRYPOINT ["bin/flume-ng", "agent"]
CMD ["-n", "agent", "-c", "conf", "-f", "hello-world.conf", "-Dflume.root.logger=INFO,console"]