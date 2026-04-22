# Sử dụng base image chính thức của Go-Judge
FROM criyle/go-judge:latest

# Cài đặt g++ cho C/C++, kèm theo Python và Java - những ngôn ngữ bắt buộc phải có cho một hệ thống OJ
RUN apt-get update && \
    apt-get install -y gcc g++ python3 && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*
