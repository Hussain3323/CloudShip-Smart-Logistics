 CloudShip — Smart Logistics & Delivery Estimation Platform

A Java-based cloud computing project that calculates shipping costs, compares delivery services and estimates parcel delivery dates through a RESTful API.

Developed using **Spring Boot, Java Swing and Microsoft Azure App Service**.

 Features

- Calculate volumetric and chargeable parcel weight.
- Generate shipping quotations based on weight and dimensions.
- Compare STANDARD, EXPRESS and PRIORITY delivery services.
- Apply destination-based shipping surcharges.
- Estimate delivery dates while excluding weekends.
- Validate user inputs and return structured error responses.
- Access the cloud-hosted REST API through a Java Swing desktop application.

 Technologies Used

| Component | Technologies |
|---|---|
| Backend | Java 21, Spring Boot, Maven |
| Desktop Client | Java Swing, Java HttpClient, Jackson |
| Cloud Hosting | Microsoft Azure App Service (PaaS) |
| Testing | JUnit, Postman |
| Development Tools | IntelliJ IDEA, Git, GitHub |

 Project Structure


CloudShip-Smart-Logistics/
├── Backend/
│   └── cloudship-backend/
├── Client/
│   └── cloudship-client/
└── README.md


REST API Endpoints

The backend exposes six RESTful endpoints under `/api/shipping`.

| Endpoint | Description |
|---|---|
| /volumetric-weight` | Calculates volumetric weight |
| /chargeable-weight` | Determines chargeable parcel weight |
| /quote` | Generates a shipping quote |
| /complete-quote` | Generates a detailed shipping quotation |
| /compare` | Compares available delivery services |
| /estimate` | Estimates delivery dates |

All endpoints use HTTP GET requests and return JSON responses.

Running the Application

Requirements:** Java JDK 21 and Maven.

Backend

Navigate to `Backend/cloudship-backend` and run:

powershell
.\mvnw.cmd spring-boot:run


The backend runs locally at `http://localhost:8080`.

Desktop Client

Open Client/cloudship-client in IntelliJ IDEA, load the Maven dependencies and run the `com.cloudship.Main` class.

The desktop client is configured to communicate with the Azure-hosted backend.

Testing

The backend successfully passed **19 automated tests** covering shipping calculations, input validation, destination surcharges and delivery-date estimation.

API functionality was also verified using Postman, including successful HTTP 200 responses and HTTP 400 error handling.

Cloud Deployment

CloudShip was deployed to Microsoft Azure App Service using an executable Spring Boot JAR and Azure CLI.

The deployment uses the Azure Free F1 App Service tier with Java 21.

Current Limitations

- Shipping rates are illustrative rather than live courier prices.
- Delivery estimates exclude weekends but not public holidays.
- No live parcel tracking or courier booking integration.
- The Free F1 hosting plan has limited resources.
- Deployment currently uses a manual process.

Future Improvements

- Real courier API integration.
- Automated CI/CD deployment.
- Enhanced monitoring and security.
- Improved delivery-date calculations.

About This Project

Developed as part of the **BSc (Hons) Computer Science** programme at Leeds Beckett University for the Cloud Computing Development module.

Developer: Syed Ghufran Hussain

GitHub: [Hussain3323](https://github.com/Hussain3323)