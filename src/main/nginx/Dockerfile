FROM nginx:alpine@sha256:7fc0fb4af7bf006aeb31aea88069976060f8f0a0a86b667126742cc17f4e31ae

RUN rm -rf /usr/share/nginx/html/*
COPY site.conf /etc/nginx/conf.d/default.conf
COPY browser/ /usr/share/nginx/html/
