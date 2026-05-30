FROM ubuntu:22.04
WORKDIR /app

# 安装常用语言和工具
RUN apt-get update && apt-get install -y \
    time \
    openjdk-17-jdk \
    gcc \
    g++ \
    python3 \
    && rm -rf /var/lib/apt/lists/*

# 验证安装
RUN java -version && \
    gcc --version && \
    python3 --version

CMD ["tail", "-f", "/dev/null"]
