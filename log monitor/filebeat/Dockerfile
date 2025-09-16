FROM docker.elastic.co/beats/filebeat:8.14.3

WORKDIR /usr/share/filebeat-custom

COPY filebeat.yml ./filebeat.yml

ENTRYPOINT ["/usr/share/filebeat/filebeat", "-c", "/usr/share/filebeat-custom/filebeat.yml"]