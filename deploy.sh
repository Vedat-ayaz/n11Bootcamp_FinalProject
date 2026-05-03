#!/usr/bin/env bash
# EC2 ilk kurulum scripti — ubuntu kullanicisi ile calistirilir.
# Kullanim: bash deploy.sh

set -e

echo "==> Docker kuruluyor..."
sudo apt-get update -qq
sudo apt-get install -y -qq ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] \
  https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | \
  sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update -qq
sudo apt-get install -y -qq docker-ce docker-ce-cli containerd.io docker-compose-plugin
sudo usermod -aG docker ubuntu
sudo systemctl enable docker

echo "==> Proje dizini olusturuluyor..."
sudo mkdir -p /opt/vedat-ecommerce
sudo chown ubuntu:ubuntu /opt/vedat-ecommerce

echo "==> Proje dosyalari kopyalaniyor..."
cp docker-compose.ec2.yml /opt/vedat-ecommerce/
cp -r infra /opt/vedat-ecommerce/

echo ""
echo "Kurulum tamamlandi."
echo ""
echo "Sonraki adimlar:"
echo "  1. /opt/vedat-ecommerce/.env dosyasini olusturun (ornegi .env.example'dan kopyalayin)"
echo "  2. cd /opt/vedat-ecommerce"
echo "  3. docker compose -f docker-compose.ec2.yml up -d"
echo ""
echo "Uygulama http://$(curl -s ifconfig.me) adresinde calismaya baslar."
