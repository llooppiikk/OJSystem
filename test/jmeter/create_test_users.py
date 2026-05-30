"""
OJ系统测试用户批量注册脚本
通过直接写入MySQL创建测试账户，绕过邮箱验证码环节。
JMeter压测前执行此脚本准备测试数据。

用法:
  pip install bcrypt pymysql
  python create_test_users.py --count 20 --password test123
"""

import pymysql
import bcrypt
import csv
import argparse
import sys

DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': 'root',
    'database': 'table',
    'charset': 'utf8mb4',
}


def hash_password(plain: str) -> str:
    """使用 BCrypt 哈希密码，与 Spring Security 兼容"""
    return bcrypt.hashpw(plain.encode('utf-8'), bcrypt.gensalt(rounds=10)).decode('utf-8')


def create_users(count: int, password: str, prefix: str = "testuser"):
    """批量创建测试用户，返回 (username, email, plain_password) 列表"""
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()

    users = []
    for i in range(1, count + 1):
        username = f"{prefix}{i}"
        email = f"{prefix}{i}@test.oj"
        hashed = hash_password(password)

        try:
            cursor.execute(
                "INSERT INTO user (username, password, email, avatar_url, create_time, update_time) "
                "VALUES (%s, %s, %s, %s, NOW(), NOW())",
                (username, hashed, email, "https://api.dicebear.com/9.x/thumbs/svg?seed=" + username)
            )
            users.append((username, email, password))
            print(f"  [{i}/{count}] 创建用户: {username}")
        except pymysql.err.IntegrityError:
            print(f"  [{i}/{count}] 跳过（已存在）: {username}")
            users.append((username, email, password))

    conn.commit()
    conn.close()
    return users


def save_csv(users: list, path: str):
    """保存测试用户凭证为 CSV（供 JMeter CSV Data Set Config 读取）"""
    with open(path, 'w', newline='', encoding='utf-8') as f:
        writer = csv.writer(f)
        writer.writerow(['username', 'email', 'password'])
        for u in users:
            writer.writerow(u)
    print(f"\nCSV 已保存到: {path}")


def main():
    parser = argparse.ArgumentParser(description='OJ系统测试用户批量注册')
    parser.add_argument('--count', type=int, default=20, help='创建用户数量（默认20）')
    parser.add_argument('--password', type=str, default='test123', help='所有测试用户的密码（默认test123）')
    parser.add_argument('--prefix', type=str, default='testuser', help='用户名前缀（默认testuser）')
    parser.add_argument('--output', type=str, default='test_users.csv', help='CSV输出路径')
    args = parser.parse_args()

    print(f"准备创建 {args.count} 个测试用户（前缀: {args.prefix}, 密码: {args.password}）...")
    print(f"数据库: {DB_CONFIG['host']}:{DB_CONFIG['port']}/{DB_CONFIG['database']}\n")

    try:
        users = create_users(args.count, args.password, args.prefix)
        save_csv(users, args.output)
        print(f"\n创建完成。共 {len(users)} 个用户可用。")
        print(f"JMeter 使用 CSV 文件: {args.output}")
    except pymysql.err.OperationalError as e:
        print(f"\n数据库连接失败: {e}")
        print("请确认 MySQL 服务已启动，且 config 中的连接信息正确。")
        sys.exit(1)


if __name__ == '__main__':
    main()
