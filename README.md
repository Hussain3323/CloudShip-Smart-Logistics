

\# CloudShip — Smart Logistics \& Delivery Estimation Platform



CloudShip is a Java-based logistics application that calculates shipping costs, compares delivery services, and estimates parcel delivery dates through a RESTful API.



The project consists of a Spring Boot backend deployed to Microsoft Azure App Service and a Java Swing desktop client that communicates with the cloud-hosted API over HTTPS.



\## Features



\- Volumetric weight calculation

\- Chargeable weight calculation

\- Shipping quotations based on parcel weight and dimensions

\- STANDARD, EXPRESS and PRIORITY delivery services

\- Destination-based surcharges

\- Comparison of shipping options

\- Estimated delivery dates excluding weekends

\- Input validation and structured HTTP error responses

\- Desktop GUI for accessing the cloud-hosted service



\## Technology Stack



\*\*Backend\*\*

\- Java 21

\- Spring Boot

\- Maven

\- REST APIs and JSON

\- JUnit testing



\*\*Desktop Client\*\*

\- Java Swing

\- Java HttpClient

\- Jackson JSON processing

\- SwingWorker for asynchronous requests



\*\*Cloud\*\*

\- Microsoft Azure App Service (PaaS)

\- Windows, Java 21

\- Azure CLI deployment

\- HTTPS



\## Project Structure



```text

CloudShip-Smart-Logistics/

├── Backend/

│   └── cloudship-backend/

│       ├── src/

│       ├── pom.xml

│       └── mvnw.cmd

├── Client/

│   └── cloudship-client/

│       ├── src/

│       └── pom.xml

└── README.md

```



\## REST API Endpoints



All endpoints use the base path `/api/shipping`.



| Method | Endpoint | Description |

|--------|----------|-------------|

| GET | `/volumetric-weight` | Calculate dimensional weight |

| GET | `/chargeable-weight` | Determine chargeable parcel weight |

| GET | `/quote` | Calculate an individual shipping quote |

| GET | `/complete-quote` | Generate a detailed shipping quote |

| GET | `/compare` | Compare available shipping services |

| GET | `/estimate` | Calculate delivery-date estimates |



\## Supported Destinations



\- UK Mainland

\- Northern Ireland

\- Scottish Highlands

\- International



\## Running the Backend Locally



Requirements:

\- Java JDK 21

\- Internet connection for Maven dependencies



Open a terminal in `Backend/cloudship-backend` and run:



```powershell

.\\mvnw.cmd spring-boot:run

```



The API runs locally at:



`http://localhost:8080/api/shipping`



\## Running Automated Tests



From the backend directory:



```powershell

.\\mvnw.cmd clean test

```



The backend was verified using 19 automated tests covering shipping calculations, destination surcharges, delivery dates and input validation.



\## Running the Desktop Client



Open `Client/cloudship-client` in IntelliJ IDEA.



Ensure Java 21 and Maven dependencies are configured, then run:



`com.cloudship.Main`



The client connects to the Azure-hosted API using HTTPS and displays shipping quotations, service comparisons and delivery estimates.



\## Cloud Deployment



The backend was packaged as an executable Spring Boot JAR and deployed to Azure App Service using Azure CLI.



Deployment platform:

\- Microsoft Azure App Service

\- Java 21

\- Java SE Embedded Web Server

\- Free F1 App Service plan



The deployment uses manual artifact uploading rather than an automated CI/CD pipeline.



\## Limitations



\- Shipping tariffs are illustrative, not live courier prices.

\- Delivery estimates exclude weekends but not public holidays.

\- No real courier tracking or booking integration.

\- Free F1 hosting has resource and scaling limitations.

\- Automated CI/CD and detailed application telemetry are not configured.



\## Future Improvements



\- Integrate real courier pricing APIs

\- Add public-holiday-aware delivery calculations

\- Implement automated CI/CD

\- Improve application monitoring

\- Introduce authentication and additional performance tests



\## Project Context



Developed as part of the BSc (Hons) Computer Science programme at Leeds Beckett University for the Cloud Computing Development module.



\## Author



Syed Ghufran Hussain



GitHub: https://github.com/Hussain3323



