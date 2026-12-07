# Оркестрация контейнеризованного ИИ-сервиса в Kubernetes (Minikube)

Итоговый проект по дисциплине «Оркестрация контейнеров и облачные технологии». Репозиторий содержит исходный код REST-сервиса анализа тональности текста на Java (Spring Boot), конфигурацию многоэтапной сборки Docker-образа, манифесты Kubernetes с автомасштабированием и настройку мониторинга через Prometheus и Grafana.

## Стек технологий

* **Язык и фреймворк:** Java 17, Spring Boot 3.2.5, Spring Boot Actuator, Micrometer
* **Контейнеризация:** Docker (Multi-stage build на базе `eclipse-temurin:17-jre-alpine`, итоговый размер ~91 МБ)
* **Оркестрация:** Kubernetes (Minikube, 2 узла), NGINX Ingress Controller, Metrics Server, HorizontalPodAutoscaler (HPA)
* **Мониторинг:** Helm, `kube-prometheus-stack` (Prometheus Operator, Grafana, ServiceMonitor)

## Структура репозитория

```text
├── src/main/
│   ├── java/com/application/
│   │   └── Application.java          # REST API (/api/sentiment) и логика анализа тональности
│   └── resources/
│       └── application.properties    # Настройки порта 8080 и экспорт метрик Actuator
├── pom.xml                           # Зависимости Maven (Web, Actuator, Micrometer)
├── Dockerfile                        # Многоэтапная сборка легковесного контейнера
├── k8s-manifests.yaml                # Deployment (3 реплики), Service (LoadBalancer), Ingress и HPA
├── servicemonitor.yaml               # Конфигурация сбора метрик Prometheus для подов приложения
└── .gitignore                        # Исключение артефактов сборки и локальных файлов IDE
```

## Инструкция по настройке

### 1. Подготовка кластера Minikube
```bash
minikube start --driver=docker --cpus=4 --memory=4096mb --nodes=2
minikube addons enable ingress
minikube addons enable metrics-server
```

### 2. Сборка Docker-образа и загрузка в кластер
```bash
docker build -t application:1.0 .
minikube image load application:1.0
```

### 3. Развертывание приложения в Kubernetes
```bash
kubectl apply -f k8s-manifests.yaml
kubectl get pods,svc,ingress,hpa
```

Для локального доступа через Ingress запустите туннель в отдельном окне терминала:
```bash
minikube tunnel
```
Проверка работы API:
```bash
curl "http://localhost/api/sentiment?text=hello"
# Ожидаемый ответ: {"sentiment":"positive","text":"hello"}
```

### 4. Настройка мониторинга (Prometheus + Grafana)
```bash
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo update
helm install prometheus prometheus-community/kube-prometheus-stack
kubectl apply -f servicemonitor.yaml
```

Доступ к веб-интерфейсу Grafana:
```bash
kubectl port-forward svc/prometheus-grafana 3000:80
```
Интерфейс доступен по адресу `http://localhost:3000`.
