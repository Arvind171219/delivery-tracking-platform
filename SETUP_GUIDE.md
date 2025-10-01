# 🚀 Quick Setup Guide

## ✅ Docker Services (Already Running)

Your Docker services are running successfully:
- ✅ **PostgreSQL** - Port 5432
- ✅ **Redis** - Port 6379
- ✅ **Kafka** - Port 9092
- ✅ **Zookeeper** - Port 2181
- ✅ **Kafka UI** - http://localhost:8090
- ✅ **Redis Commander** - http://localhost:8081

## 🎯 Running the Application

### Option 1: Using IntelliJ IDEA (RECOMMENDED)

1. **Open IntelliJ IDEA**
2. **File → Open** → Select the `delivery-tracking-platform` folder
3. Wait for Maven to download dependencies (see bottom-right progress bar)
4. Find `DeliveryTrackingApplication.java` in the project tree
5. **Right-click → Run 'DeliveryTrackingApplication'**

OR click the **green Run button** (▶️) at the top-right corner.

### Option 2: Using Command Line (If Maven is installed)

```bash
mvn clean install
mvn spring-boot:run
```

## 🌐 Access the Application

Once the Spring Boot application starts (look for "Started DeliveryTrackingApplication" in console):

### 📱 **Web UI:**
- **Homepage**: http://localhost:8080/
- **Login**: http://localhost:8080/login.html
- **Track Delivery**: http://localhost:8080/tracking.html
- **Dashboard** (after login): http://localhost:8080/dashboard.html

### 📚 **API Documentation:**
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

### 🔧 **Monitoring:**
- **Health Check**: http://localhost:8080/actuator/health
- **Metrics**: http://localhost:8080/actuator/metrics
- **Kafka UI**: http://localhost:8090
- **Redis Commander**: http://localhost:8081

## 🔑 Demo Accounts

Click the colored buttons on the login page or use these credentials:

| Username | Password | Role |
|----------|----------|------|
| **admin** | admin123 | ADMIN |
| **test_driver** | admin123 | DRIVER |
| **test_customer** | admin123 | CUSTOMER |

## 📝 Testing the Application

### 1. Login
- Go to: http://localhost:8080/login.html
- Click **"Admin"** demo button (or enter: username=`admin`, password=`admin123`)
- Click **Login**

### 2. Create a Delivery
- After login, you'll be at the Dashboard
- Click **"New Delivery"** in the sidebar
- Fill in the form (use sample coordinates):
  - Pickup: Latitude `40.7128`, Longitude `-74.0060` (New York)
  - Delivery: Latitude `40.7589`, Longitude `-73.9851` (Central Park)
- Click **"Create Delivery"**
- You'll get a tracking number like: `DLV-20250101-ABC123`

### 3. Track the Delivery
- Go to: http://localhost:8080/tracking.html
- Enter your tracking number
- Click **"Track"**
- You'll see the delivery on a live map!

## 🐛 Troubleshooting

### Application Won't Start
1. **Check if port 8080 is free:**
   ```bash
   netstat -ano | findstr :8080
   ```
2. **Verify Docker services are running:**
   ```bash
   docker-compose ps
   ```
3. **Check application logs in IntelliJ console**

### Cannot Access URLs
1. **Wait for app to fully start** - Look for this in console:
   ```
   Started DeliveryTrackingApplication in X.XXX seconds
   project is running
   ```
2. **Check the port** - Application runs on http://localhost:8080

### Database Connection Issues
```bash
# Restart Docker services
docker-compose down
docker-compose up -d
```

## 📊 API Endpoints Reference

All API endpoints are prefixed with `/api/v1`:

- **Authentication**: `/api/v1/auth/login`, `/api/v1/auth/register`
- **Deliveries**: `/api/v1/deliveries`
- **Drivers**: `/api/v1/drivers`
- **Tracking**: `/api/v1/tracking/{trackingNumber}/live`

## 🎓 Next Steps

1. **Explore the Dashboard** - Create deliveries, view stats
2. **Try Real-time Tracking** - Watch deliveries on the map
3. **Check Swagger API Docs** - Test APIs at http://localhost:8080/swagger-ui/index.html
4. **Monitor Kafka** - View events at http://localhost:8090
5. **Inspect Redis** - Check cache at http://localhost:8081

## 📞 Need Help?

- Check console logs in IntelliJ
- Verify all Docker services: `docker-compose ps`
- See full README.md for detailed documentation
