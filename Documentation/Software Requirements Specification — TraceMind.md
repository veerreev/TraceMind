# Software Requirements Specification

## TraceMind  
### AI-Assisted Root Cause Analysis for Distributed Systems

**Document Version:** 1.0  
**Project Type:** B.Tech Final Year Major Project  
**Team Size:** 3  
**Document Status:** Initial SRS  
**Target Platform:** Web-based distributed observability and analysis platform

---

# 1. Introduction

## 1.1 Purpose

This Software Requirements Specification defines the functional, non-functional, data, machine-learning, research, interface, deployment, and operational requirements for **TraceMind**.

TraceMind is an AI-assisted observability and root-cause analysis platform designed to monitor distributed applications, detect abnormal system behaviour, analyze dependencies among services, and identify the most probable root cause of an incident.

The system is intended primarily as a research and educational platform for studying:

- distributed systems;
- observability;
- anomaly detection;
- root-cause analysis;
- service dependency modelling;
- machine learning for system telemetry;
- fault propagation;
- system reliability;
- scalable data processing.

TraceMind is not intended to replace commercial production observability platforms in its initial version. Its primary objective is to provide a working experimental platform through which different approaches to anomaly detection and root-cause analysis can be implemented, evaluated, and compared.

---

# 2. Project Overview

## 2.1 Problem Statement

Modern software systems are increasingly composed of multiple interconnected services.

A user request may pass through several components before completion.

For example:

```text
Client
  |
  v
API Gateway
  |
  v
Order Service
  |
  +-----------------+
  |                 |
  v                 v
Payment Service   Inventory Service
  |                 |
  v                 v
PostgreSQL         Redis
```

When one component fails or experiences degraded performance, the problem may propagate through dependent services.

For example:

```text
Database slowdown
       |
       v
Payment Service latency increases
       |
       v
Checkout requests begin waiting
       |
       v
API response time increases
       |
       v
Users experience slow checkout
```

A conventional monitoring system may show that several components are unhealthy, but identifying the component that originally caused the failure can still require significant manual investigation.

TraceMind aims to automate part of this process by combining:

```text
Metrics
   +
Distributed Traces
   +
Service Dependencies
   +
Machine Learning
   |
   v
Anomaly Detection
   |
   v
Root Cause Analysis
   |
   v
Incident Explanation
```

---

# 3. Project Objectives

The primary objectives of TraceMind are:

1. Monitor a distributed application consisting of multiple services.

2. Collect telemetry from these services.

3. Detect abnormal system behaviour automatically.

4. Identify services affected during an incident.

5. reconstruct or maintain the dependency graph between services.

6. Analyze the temporal and structural propagation of failures.

7. Estimate the service or infrastructure component most likely responsible for an incident.

8. Present incidents and supporting evidence through a dashboard.

9. Allow controlled faults to be injected into an experimental distributed environment.

10. Generate datasets containing normal and faulty system behaviour.

11. Train and evaluate machine-learning models using collected telemetry.

12. Compare ML-based root-cause analysis with simpler baseline approaches.

13. Provide an experimentation platform suitable for research into distributed-system failure diagnosis.

---

# 4. Scope

## 4.1 In Scope

TraceMind shall initially support:

- a controlled distributed microservice environment;
- collection of application and infrastructure metrics;
- collection of distributed traces;
- service dependency discovery;
- fault injection;
- telemetry preprocessing;
- anomaly detection;
- incident detection;
- service-level anomaly scoring;
- root-cause ranking;
- visualization of service health;
- visualization of service dependencies;
- visualization of incidents;
- storage of historical telemetry;
- storage of experiment results;
- machine-learning model training;
- machine-learning model evaluation;
- comparison with baseline algorithms.

---

## 4.2 Extended Scope

Depending on development progress, later versions may additionally include:

- centralized log analysis;
- message-stream processing using Apache Kafka or an equivalent broker;
- Kubernetes deployment;
- temporal deep-learning models;
- Graph Neural Networks;
- automated root-cause explanation using an LLM;
- automated remediation suggestions;
- real-time model inference;
- model drift detection;
- adaptive thresholds;
- multi-cluster monitoring;
- cloud deployment;
- distributed model workers;
- alert notifications.

These capabilities are considered extensions rather than mandatory requirements for the initial working version.

---

## 4.3 Out of Scope

The initial version shall not attempt to provide:

- complete replacement for commercial observability platforms;
- guaranteed diagnosis of every possible distributed-system failure;
- autonomous modification of production infrastructure;
- autonomous deletion, restart, scaling, or repair of production services;
- enterprise-level multi-tenancy;
- billing functionality;
- commercial SLA guarantees;
- support for every telemetry protocol;
- training of large foundation models from scratch.

---

# 5. Intended Users

## 5.1 Developer

A developer uses TraceMind to monitor services and investigate application failures.

The developer should be able to determine:

- whether an incident occurred;
- which services were affected;
- when abnormal behaviour began;
- what telemetry changed;
- what service TraceMind considers the likely root cause;
- why that service was selected.

---

## 5.2 System Administrator / Operator

An operator may use TraceMind to observe:

- system health;
- infrastructure metrics;
- running services;
- current incidents;
- historical incidents;
- detected anomalies.

---

## 5.3 Researcher

A researcher may use TraceMind to:

- inject predefined faults;
- generate telemetry datasets;
- train anomaly-detection models;
- compare RCA algorithms;
- measure detection accuracy;
- measure root-cause localization accuracy;
- investigate failure propagation.

---

## 5.4 Project Administrator

An administrator may configure:

- monitored applications;
- services;
- experiments;
- anomaly thresholds;
- model versions;
- telemetry retention settings.

---

# 6. Stakeholders

Primary stakeholders include:

- project team members;
- project supervisor;
- university evaluators;
- researchers experimenting with failure diagnosis;
- developers interested in observability;
- system administrators.

---

# 7. Definitions and Terminology

| Term | Definition |
|---|---|
| Telemetry | Operational data emitted by software systems. |
| Metric | Numeric measurement representing system behaviour over time. |
| Trace | Representation of the path taken by a request through a distributed application. |
| Span | A single operation within a distributed trace. |
| Log | Timestamped event generated by an application or infrastructure component. |
| Anomaly | Behaviour significantly different from expected system behaviour. |
| Incident | A detected abnormal condition requiring investigation. |
| Root Cause | Component or event considered responsible for initiating an incident. |
| RCA | Root Cause Analysis. |
| Service Dependency Graph | Graph representing communication relationships between services. |
| Fault Injection | Deliberate introduction of controlled failures. |
| Baseline Model | Simple approach used for comparison against a proposed model. |
| Inference | Process of generating predictions using a trained ML model. |
| Feature | Input variable provided to a machine-learning model. |
| Fault Propagation | Spread of the effects of one component's failure to dependent components. |
| Ground Truth | Known correct root cause associated with a controlled experiment. |

---

# 8. System Context

TraceMind will monitor a target distributed application.

A simplified system context is:

```text
                  +----------------------+
                  |    Load Generator    |
                  +----------+-----------+
                             |
                             v
                  +----------------------+
                  | Target Application   |
                  |                      |
                  | Multiple Services    |
                  | DB / Cache / APIs    |
                  +----------+-----------+
                             |
                        Telemetry
                             |
                             v
                 +-----------------------+
                 | Telemetry Collection  |
                 +-----------+-----------+
                             |
                             v
                 +-----------------------+
                 | Processing Pipeline   |
                 +-----------+-----------+
                             |
                   +---------+---------+
                   |                   |
                   v                   v
          +----------------+   +----------------+
          | Anomaly Engine |   | Dependency     |
          |                |   | Graph          |
          +--------+-------+   +--------+-------+
                   |                    |
                   +---------+----------+
                             |
                             v
                    +----------------+
                    |   RCA Engine   |
                    +--------+-------+
                             |
                             v
                    +----------------+
                    | Incident Store |
                    +--------+-------+
                             |
                             v
                    +----------------+
                    | Web Dashboard  |
                    +----------------+
```

---

# 9. High-Level Architecture

TraceMind should follow a modular architecture consisting of the following logical components.

## 9.1 Target Application

A sample distributed application containing approximately three to six services shall be used for testing.

Example:

```text
API Gateway
     |
     v
Order Service
     |
     +------------+
     |            |
     v            v
Payment       Inventory
     |            |
     v            v
PostgreSQL      Redis
```

---

## 9.2 Telemetry Collection Layer

Responsible for collecting:

- metrics;
- traces;
- optionally logs.

OpenTelemetry or an equivalent open observability standard should be preferred.

---

## 9.3 Telemetry Storage Layer

Stores historical telemetry required for:

- dashboard visualization;
- anomaly analysis;
- experiment replay;
- ML dataset construction.

---

## 9.4 Feature Processing Layer

Transforms raw telemetry into machine-learning features.

Examples include:

```text
average CPU usage
maximum CPU usage
memory utilization
request throughput
error rate
average latency
p95 latency
latency slope
database latency
dependency count
queue size
```

---

## 9.5 Anomaly Detection Engine

Processes telemetry and determines whether behaviour is normal or anomalous.

---

## 9.6 Dependency Analysis Engine

Constructs or maintains service-to-service dependency relationships.

---

## 9.7 Root Cause Analysis Engine

Combines:

```text
anomaly information
+
dependency information
+
temporal information
+
optional ML predictions
```

to rank probable root causes.

---

## 9.8 Fault Injection Module

Introduces controlled failures into the experimental application.

---

## 9.9 Experiment Management Module

Tracks experiments and associates telemetry with known injected faults.

---

## 9.10 Dashboard

Provides visual access to:

- system health;
- service health;
- telemetry;
- dependencies;
- anomalies;
- incidents;
- root-cause predictions;
- experiment results.

---

# 10. Functional Requirements

---

# 10.1 Service Registration and Discovery

### FR-SVC-001 — Service Registration

TraceMind shall maintain information about each monitored service.

Each service record should include:

```text
service ID
service name
service type
host/container identifier
port
environment
status
creation timestamp
last-seen timestamp
```

### FR-SVC-002 — Service Health

The system shall determine whether a registered service is currently active or unavailable.

### FR-SVC-003 — Service Metadata

The system shall allow metadata to be associated with services.

Examples include:

```text
database
API
cache
gateway
worker
message broker
```

### FR-SVC-004 — Service Discovery

Where supported by telemetry, TraceMind should automatically identify previously unknown services communicating with monitored services.

---

# 10.2 Metrics Collection

### FR-MET-001 — Metric Ingestion

The system shall ingest metrics associated with monitored services.

### FR-MET-002 — Supported Metrics

The initial version should support at minimum:

- CPU utilization;
- memory utilization;
- request count;
- request throughput;
- request latency;
- error count;
- error rate.

Where available, TraceMind may additionally support:

- database connection usage;
- cache hit ratio;
- queue length;
- network latency;
- disk utilization.

### FR-MET-003 — Timestamping

Every metric measurement shall contain a timestamp.

### FR-MET-004 — Service Association

Every service-level metric shall be associated with the service that generated it.

### FR-MET-005 — Historical Metrics

The system shall store historical metric measurements.

### FR-MET-006 — Metric Query

The dashboard shall allow metric history to be retrieved for a selected service and time interval.

### FR-MET-007 — Metric Aggregation

The system should support calculation of aggregates such as:

```text
mean
minimum
maximum
median
standard deviation
p95
p99
```

where applicable.

---

# 10.3 Distributed Trace Collection

### FR-TRC-001 — Trace Ingestion

The system shall receive traces generated by requests travelling through monitored services.

### FR-TRC-002 — Trace Identification

Each trace shall have a unique trace identifier.

### FR-TRC-003 — Span Storage

TraceMind shall store individual spans belonging to a trace.

### FR-TRC-004 — Parent-Child Relationships

The system shall preserve parent-child relationships between spans.

### FR-TRC-005 — Service Information

Each span should identify the service responsible for the operation.

### FR-TRC-006 — Duration

Each span shall record its execution duration.

### FR-TRC-007 — Status

Where available, spans should include completion or error status.

### FR-TRC-008 — Trace Visualization

The dashboard should display the sequence of service calls for a selected trace.

Example:

```text
Gateway             25 ms
  |
  +-- Order          51 ms
        |
        +-- Payment  122 ms
              |
              +-- DB 89 ms
```

---

# 10.4 Dependency Graph

### FR-GRF-001 — Graph Construction

The system shall construct a directed dependency graph from observed service communication.

### FR-GRF-002 — Graph Nodes

Each monitored service shall be represented as a node.

### FR-GRF-003 — Graph Edges

Communication between two services shall create a directed edge.

Example:

```text
Order -> Payment
```

### FR-GRF-004 — Edge Statistics

The system should associate information with dependency edges, including:

```text
request count
average latency
error rate
```

### FR-GRF-005 — Graph Updates

The graph shall update when new communication relationships are discovered.

### FR-GRF-006 — Graph Visualization

The dashboard shall display the service dependency graph.

### FR-GRF-007 — Incident Highlighting

Services affected during an incident should be visually distinguishable from healthy services.

---

# 10.5 Fault Injection

### FR-FLT-001 — Controlled Fault Injection

The experimental environment shall support deliberate introduction of controlled faults.

### FR-FLT-002 — Supported Fault Types

The initial implementation should support at least four categories of failure.

Recommended initial faults are:

```text
service termination
CPU saturation
database delay
network delay
```

Additional faults may include:

```text
memory exhaustion
packet loss
database connection exhaustion
cache failure
high error rate
slow database query
queue overload
retry storm
```

### FR-FLT-003 — Fault Metadata

Each fault-injection event shall record:

```text
experiment ID
fault type
target component
start timestamp
end timestamp
parameters
```

### FR-FLT-004 — Fault Reproducibility

Fault scenarios should be reproducible using predefined configuration or scripts.

### FR-FLT-005 — Safety

Fault injection shall only operate against designated test environments.

The system shall not provide functionality intended to disrupt arbitrary external systems.

---

# 10.6 Experiment Management

### FR-EXP-001 — Experiment Creation

The system shall allow a new experiment to be defined.

### FR-EXP-002 — Experiment Identifier

Every experiment shall receive a unique identifier.

### FR-EXP-003 — Ground Truth

The injected root cause shall be stored as the ground-truth root cause for controlled experiments.

### FR-EXP-004 — Experiment States

An experiment may have states such as:

```text
CREATED
RUNNING
COMPLETED
FAILED
CANCELLED
```

### FR-EXP-005 — Experiment History

Users shall be able to review previous experiments.

### FR-EXP-006 — Experiment Telemetry Association

Telemetry collected during an experiment shall be associable with that experiment.

### FR-EXP-007 — Experiment Result

The system shall record:

```text
actual root cause
predicted root cause
detection timestamp
prediction confidence
affected services
model version
```

---

# 10.7 Dataset Generation

### FR-DAT-001 — Dataset Construction

The system shall support transforming experiment telemetry into datasets suitable for machine-learning analysis.

### FR-DAT-002 — Labels

Controlled experiments shall provide labels identifying:

```text
normal/anomalous state
fault category
affected service
actual root cause
```

where applicable.

### FR-DAT-003 — Feature Windows

The system should support aggregating telemetry into configurable time windows.

Example:

```text
5 seconds
10 seconds
30 seconds
60 seconds
```

### FR-DAT-004 — Dataset Export

Processed experiment data should be exportable into commonly used structured formats such as CSV or JSON.

### FR-DAT-005 — Dataset Version

Generated research datasets should include a dataset version identifier.

---

# 10.8 Data Preprocessing

### FR-PRE-001 — Missing Values

The preprocessing module shall define a strategy for missing telemetry values.

### FR-PRE-002 — Normalization

Features may be normalized or standardized where required by the selected ML algorithm.

### FR-PRE-003 — Feature Extraction

The preprocessing module shall generate features from telemetry windows.

### FR-PRE-004 — Temporal Features

The system should support derived temporal features such as:

```text
rate of change
moving average
rolling standard deviation
trend/slope
previous-window comparison
```

### FR-PRE-005 — Reproducibility

The preprocessing configuration used for each training run shall be recorded.

---

# 10.9 Anomaly Detection

### FR-ANM-001 — Anomaly Score

TraceMind shall calculate an anomaly score for monitored services.

### FR-ANM-002 — Normal/Anomalous Classification

The system shall determine whether observed behaviour should be classified as normal or anomalous.

### FR-ANM-003 — Baseline Detector

The project shall implement at least one non-ML baseline anomaly detector.

Examples include:

```text
static thresholds
z-score
moving-average deviation
```

### FR-ANM-004 — Machine-Learning Detector

The project shall implement at least one ML-based anomaly detector.

Possible algorithms include:

```text
Isolation Forest
Random Forest
XGBoost
One-Class SVM
Autoencoder
```

### FR-ANM-005 — Model Comparison

The system shall support evaluating multiple anomaly detection approaches using the same test data.

### FR-ANM-006 — Detection Timestamp

Every detected anomaly shall include the timestamp at which it was detected.

### FR-ANM-007 — Affected Service

Detected anomalies shall identify the service associated with the abnormal behaviour.

---

# 10.10 Incident Detection

### FR-INC-001 — Incident Creation

TraceMind shall create an incident when observed anomalies satisfy configured incident criteria.

### FR-INC-002 — Incident Identifier

Each incident shall receive a unique identifier.

### FR-INC-003 — Incident Start Time

Each incident shall store its estimated start time.

### FR-INC-004 — Affected Services

The system shall associate affected services with the incident.

### FR-INC-005 — Incident Severity

The system should assign an incident severity.

Possible categories:

```text
LOW
MEDIUM
HIGH
CRITICAL
```

### FR-INC-006 — Incident Status

Incidents should support states such as:

```text
OPEN
INVESTIGATING
RESOLVED
```

### FR-INC-007 — Incident History

Users shall be able to inspect previous incidents.

---

# 10.11 Root Cause Analysis

### FR-RCA-001 — Root Cause Ranking

TraceMind shall generate a ranked list of probable root-cause services for a detected incident.

### FR-RCA-002 — Root Cause Score

Each candidate shall receive a numerical or normalized root-cause score.

Example:

```text
PostgreSQL          0.91
Payment Service     0.67
Order Service       0.38
API Gateway         0.21
```

### FR-RCA-003 — Dependency Information

The RCA engine shall be capable of using service dependency relationships during analysis.

### FR-RCA-004 — Temporal Information

The RCA engine should consider when anomalies first appeared in individual services.

### FR-RCA-005 — Anomaly Scores

The RCA engine shall be capable of incorporating anomaly scores generated by the anomaly detector.

### FR-RCA-006 — Baseline RCA

At least one simple baseline RCA algorithm shall be implemented.

Example:

```text
root cause =
service with highest anomaly score
```

### FR-RCA-007 — Dependency-Aware RCA

TraceMind shall implement an RCA approach that uses dependency information in addition to anomaly scores.

### FR-RCA-008 — RCA Evidence

The system shall retain evidence supporting a root-cause prediction.

Evidence may include:

```text
anomaly score
anomaly start time
dependency position
metric changes
affected downstream services
trace latency changes
```

### FR-RCA-009 — Ground-Truth Comparison

For controlled experiments, predicted root causes shall be compared against known ground truth.

---

# 10.12 Machine-Learning Model Training

### FR-ML-001 — Training Dataset

The system shall support training ML models using generated or externally provided datasets.

### FR-ML-002 — Dataset Split

Training procedures shall separate data into appropriate subsets such as:

```text
training
validation
testing
```

### FR-ML-003 — Model Configuration

The system shall record the configuration used to train a model.

### FR-ML-004 — Model Versioning

Every trained model used in formal experiments shall have an identifiable version.

### FR-ML-005 — Model Persistence

Trained models shall be capable of being stored and loaded without retraining.

### FR-ML-006 — Evaluation

Models shall be evaluated using suitable metrics.

Depending on the task, these may include:

```text
accuracy
precision
recall
F1-score
ROC-AUC
false-positive rate
root-cause localization accuracy
Top-K accuracy
```

### FR-ML-007 — Reproducible Experiments

Where practical, ML experiments shall record:

```text
model
hyperparameters
dataset version
features
random seed
training timestamp
evaluation results
```

---

# 10.13 Dashboard

### FR-UI-001 — System Overview

The dashboard shall display an overview of monitored system health.

### FR-UI-002 — Service List

Users shall be able to view monitored services.

### FR-UI-003 — Service Health

Each service should display a health indication.

Example:

```text
HEALTHY
WARNING
ANOMALOUS
UNAVAILABLE
```

### FR-UI-004 — Metrics Visualization

Users shall be able to view time-series graphs of important metrics.

### FR-UI-005 — Dependency Visualization

Users shall be able to view the service dependency graph.

### FR-UI-006 — Incident List

The dashboard shall display detected incidents.

### FR-UI-007 — Incident Details

Selecting an incident shall show:

```text
incident ID
start time
severity
affected services
probable root cause
confidence/score
supporting evidence
```

### FR-UI-008 — Root Cause Visualization

The dashboard should visually identify the predicted root cause within the dependency graph.

### FR-UI-009 — Historical View

Users should be able to inspect historical incidents.

### FR-UI-010 — Experiment View

Researchers should be able to inspect experiment results.

---

# 10.14 Search and Filtering

### FR-SRH-001 — Incident Filter

Users should be able to filter incidents according to:

```text
time range
severity
service
status
```

### FR-SRH-002 — Service Filter

Users should be able to select specific services for detailed analysis.

### FR-SRH-003 — Experiment Filter

Researchers should be able to filter experiments by fault type or root cause.

---

# 10.15 Configuration

### FR-CFG-001 — Threshold Configuration

Authorized users should be able to configure anomaly thresholds for baseline algorithms.

### FR-CFG-002 — Time Window

The telemetry aggregation window should be configurable.

### FR-CFG-003 — Model Selection

The analysis pipeline should allow selection of the active ML model.

### FR-CFG-004 — Retention Configuration

Telemetry retention periods should be configurable where practical.

---

# 11. Research Requirements

Research capability is a central requirement of TraceMind.

## 11.1 Primary Research Question

The initial research question may be defined as:

> **Does incorporating service-dependency and temporal information alongside telemetry anomaly scores improve root-cause localization in distributed systems compared with anomaly-score-only approaches?**

---

## 11.2 Research Hypothesis

A possible hypothesis is:

> A dependency-aware root-cause analysis algorithm using telemetry anomaly scores, anomaly timing, and service dependency information will achieve higher root-cause localization accuracy than approaches based solely on individual service anomaly scores.

---

## 11.3 Experimental Variables

Independent variables may include:

```text
fault category
traffic intensity
number of services
fault duration
anomaly-detection algorithm
RCA algorithm
telemetry modality
```

Dependent variables may include:

```text
anomaly detection accuracy
root-cause accuracy
Top-K root-cause accuracy
detection latency
false-positive rate
false-negative rate
processing latency
```

---

## 11.4 Required Baselines

At minimum, the project should compare the proposed RCA method against:

### Baseline 1

Static threshold-based anomaly detection.

### Baseline 2

ML-based service anomaly detection without dependency awareness.

### Proposed Approach

Dependency-aware RCA.

Possible future comparisons include:

```text
temporal RCA
graph-based RCA
GNN-based RCA
multimodal RCA
```

---

## 11.5 Repeatability

Each fault category should be executed multiple times wherever practical.

Results should not be based on a single demonstration run.

---

## 11.6 Experimental Isolation

Experiments should attempt to control unrelated variables wherever possible.

---

## 11.7 Ground Truth

Fault injection shall provide known ground-truth information.

For example:

```json
{
  "experiment": 47,
  "fault": "database_latency",
  "target": "postgresql",
  "rootCause": "postgresql"
}
```

---

# 12. Non-Functional Requirements

---

# 12.1 Performance

### NFR-PERF-001

Telemetry ingestion shall not significantly interfere with the operation of the monitored experimental application.

### NFR-PERF-002

For the initial experimental deployment, new telemetry should become available for analysis within approximately 5–15 seconds.

### NFR-PERF-003

The incident dashboard should normally load incident information within three seconds under expected experimental workloads.

### NFR-PERF-004

Root-cause analysis should complete within a practical time window after incident detection.

A target for the initial version is:

```text
< 10 seconds
```

after sufficient telemetry has been collected.

This value may be adjusted based on experimental results.

---

# 12.2 Scalability

### NFR-SCL-001

The architecture shall avoid unnecessary coupling between telemetry collection, anomaly detection, RCA, and visualization.

### NFR-SCL-002

Components should be independently replaceable where practical.

### NFR-SCL-003

The initial implementation should support at least 3–6 simultaneously monitored services.

### NFR-SCL-004

The design should allow later scaling to larger service graphs without requiring a complete architectural rewrite.

### NFR-SCL-005

Future versions should support horizontal scaling of telemetry-processing workers.

---

# 12.3 Reliability

### NFR-REL-001

Failure of the dashboard shall not cause the monitored target application to fail.

### NFR-REL-002

Temporary failure of the analysis engine should not corrupt stored historical telemetry.

### NFR-REL-003

The platform should recover gracefully when an analysis component is restarted.

### NFR-REL-004

Experiment metadata shall not be lost during a successfully completed experiment under normal operation.

---

# 12.4 Availability

### NFR-AVL-001

TraceMind is an academic experimental platform and therefore does not require enterprise-grade uptime.

### NFR-AVL-002

Individual analysis components should be restartable independently where possible.

---

# 12.5 Maintainability

### NFR-MNT-001

The system shall follow modular architecture.

### NFR-MNT-002

Major components should have clearly defined responsibilities.

### NFR-MNT-003

Configuration values should not be unnecessarily hard-coded.

### NFR-MNT-004

Source code shall follow consistent formatting and naming conventions.

### NFR-MNT-005

Major modules shall include technical documentation.

### NFR-MNT-006

Complex RCA and ML logic shall contain appropriate documentation explaining assumptions and behaviour.

---

# 12.6 Extensibility

### NFR-EXT-001

A new anomaly-detection model should be addable without rewriting the complete platform.

### NFR-EXT-002

A new RCA algorithm should be addable with minimal changes to unrelated modules.

### NFR-EXT-003

New fault-injection scenarios should be definable independently.

### NFR-EXT-004

The telemetry layer should allow additional metric types to be introduced.

---

# 12.7 Usability

### NFR-USA-001

The dashboard shall clearly distinguish normal and abnormal system behaviour.

### NFR-USA-002

Incident information shall be presented without requiring the user to inspect raw database records.

### NFR-USA-003

Root-cause predictions shall provide supporting evidence rather than only displaying a prediction label.

### NFR-USA-004

Terminology shall be consistent across the user interface.

---

# 12.8 Security

### NFR-SEC-001

Administrative functionality should only be accessible to authorized users where authentication is implemented.

### NFR-SEC-002

Fault-injection functionality must be restricted to registered experimental environments.

### NFR-SEC-003

TraceMind shall not expose database credentials or secret configuration values through the dashboard.

### NFR-SEC-004

Sensitive application configuration shall be stored separately from source code wherever practical.

### NFR-SEC-005

Inputs received through APIs shall be validated.

### NFR-SEC-006

The system should protect against common web vulnerabilities applicable to the chosen technology stack.

---

# 12.9 Privacy

### NFR-PRV-001

The experimental target application should avoid processing unnecessary personally identifiable information.

### NFR-PRV-002

Telemetry used for research should not intentionally contain passwords, authentication tokens, or private credentials.

### NFR-PRV-003

If user-identifiable data is introduced in future experiments, anonymization or pseudonymization should be considered.

---

# 12.10 Portability

### NFR-PRT-001

The development environment should support deployment through containers.

### NFR-PRT-002

The core project should be runnable on standard developer hardware without requiring specialized AI accelerators.

### NFR-PRT-003

GPU hardware shall not be considered mandatory for the minimum viable version.

---

# 12.11 Reproducibility

### NFR-REP-001

The system environment should be reproducible using configuration files and container definitions.

### NFR-REP-002

Fault scenarios shall be scriptable.

### NFR-REP-003

ML experiments shall record sufficient configuration information to allow repeated execution.

---

# 12.12 Explainability

### NFR-EXP-001

Root-cause results shall include evidence supporting the prediction.

### NFR-EXP-002

Where possible, ML predictions should expose relevant input features or factors influencing the decision.

### NFR-EXP-003

The system shall avoid presenting uncertain model predictions as guaranteed facts.

---

# 13. Machine-Learning Requirements

## 13.1 Initial ML Scope

The first version should favor classical ML over deep-learning architectures.

Recommended progression:

```text
Threshold baseline
        |
        v
Statistical anomaly detection
        |
        v
Isolation Forest / Random Forest
        |
        v
Dependency-aware RCA
        |
        v
Temporal ML
        |
        v
Graph-based ML
```

---

## 13.2 Required ML Pipeline

The system should support the following logical workflow:

```text
Raw Telemetry
      |
      v
Cleaning
      |
      v
Windowing
      |
      v
Feature Extraction
      |
      v
Dataset
      |
      +---------> Training
      |
      +---------> Validation
      |
      +---------> Testing
                      |
                      v
                  Evaluation
                      |
                      v
                  Model Store
                      |
                      v
                   Inference
```

---

## 13.3 Feature Examples

Potential features include:

### Metrics

```text
CPU mean
CPU maximum
CPU slope

memory mean
memory slope

request rate

error count
error rate

mean latency
p95 latency
p99 latency
```

### Trace-Based Features

```text
average span duration
failed span count
trace duration
number of downstream calls
dependency latency
```

### Graph Features

Possible later features include:

```text
in-degree
out-degree
dependency depth
number of anomalous downstream nodes
number of anomalous upstream nodes
```

---

# 14. Root Cause Scoring

The initial root-cause algorithm may combine several factors.

Conceptually:

```text
RCA Score =
    w1 * anomaly_score
  + w2 * temporal_score
  + w3 * dependency_score
  + w4 * propagation_score
```

Where:

```text
anomaly_score
= estimated abnormality of service

temporal_score
= likelihood based on when the service became anomalous

dependency_score
= structural importance/relevance within affected dependency path

propagation_score
= evidence that failure propagated from this service to others
```

The exact formulation shall be considered part of the project's research work and therefore may change during experimentation.

---

# 15. Data Requirements

## 15.1 Service Data

The system shall maintain service records.

Example conceptual schema:

```text
Service
-------
service_id
service_name
service_type
status
host
environment
created_at
last_seen
```

---

## 15.2 Metric Data

```text
Metric
------
metric_id
service_id
metric_name
metric_value
timestamp
```

---

## 15.3 Trace Data

```text
Trace
-----
trace_id
start_time
end_time
duration
status
```

---

## 15.4 Span Data

```text
Span
----
span_id
trace_id
parent_span_id
service_id
operation
start_time
end_time
duration
status
```

---

## 15.5 Incident Data

```text
Incident
--------
incident_id
start_time
end_time
severity
status
predicted_root_cause
root_cause_score
model_version
```

---

## 15.6 Experiment Data

```text
Experiment
----------
experiment_id
fault_type
target_service
start_time
end_time
status
ground_truth
configuration
```

---

## 15.7 Prediction Data

```text
Prediction
----------
prediction_id
incident_id
service_id
rank
score
model_version
timestamp
```

---

# 16. External Interface Requirements

---

# 16.1 User Interface

TraceMind shall provide a browser-based interface.

Suggested major screens include:

```text
System Overview
Service Details
Dependency Graph
Metrics Explorer
Trace Explorer
Incidents
Incident Details
Experiments
Experiment Results
Model Evaluation
Configuration
```

---

# 16.2 API Interfaces

TraceMind should expose REST APIs or equivalent interfaces for communication among its backend and frontend components.

Possible API categories include:

```text
/api/services
/api/metrics
/api/traces
/api/incidents
/api/experiments
/api/models
/api/rca
```

The exact endpoint structure shall be determined during system design.

---

# 16.3 Telemetry Interface

The system should preferably use OpenTelemetry-compatible instrumentation for collecting telemetry from applications.

---

# 16.4 Database Interface

Backend modules shall access persistent storage through clearly defined repository or data-access abstractions.

---

# 17. Suggested Technology Stack

The following represents a possible implementation rather than a strict SRS requirement.

## Target Microservices

```text
Spring Boot
```

This allows the team to reuse existing Java/backend knowledge.

## ML and Analysis

```text
Python
Pandas
NumPy
scikit-learn
PyTorch — later if needed
```

## Observability

```text
OpenTelemetry
```

## Database

Initial version:

```text
PostgreSQL
```

Additional telemetry-oriented storage may be introduced later.

## Frontend

Possible choices:

```text
React
or
another lightweight web framework
```

## Deployment

Initial:

```text
Docker
Docker Compose
```

Later:

```text
Kubernetes
```

## Streaming

Initial implementation does not require a distributed event broker.

Later versions may introduce:

```text
Apache Kafka
```

if telemetry volume or architectural requirements justify it.

---

# 18. Fault Scenarios

The following scenarios are recommended for the initial experimental dataset.

## Scenario F1 — Database Latency

Artificial delay is introduced into database operations.

Expected propagation:

```text
Database latency
      |
      v
Payment latency
      |
      v
Order latency
      |
      v
Gateway latency
```

---

## Scenario F2 — CPU Saturation

One service experiences artificially high CPU utilization.

Expected result:

```text
processing delay
      |
      v
service latency increases
      |
      v
dependent services slow down
```

---

## Scenario F3 — Service Failure

A target service is terminated.

Expected result:

```text
failed requests
timeouts
upstream errors
```

---

## Scenario F4 — Network Delay

Latency is introduced between two services.

Expected result:

```text
span duration increases
upstream latency increases
possible timeout propagation
```

---

# 19. Incident Lifecycle

A typical incident should follow:

```text
NORMAL OPERATION
       |
       v
FAULT OCCURS
       |
       v
TELEMETRY CHANGES
       |
       v
ANOMALY DETECTED
       |
       v
INCIDENT CREATED
       |
       v
AFFECTED SERVICES IDENTIFIED
       |
       v
DEPENDENCY GRAPH ANALYZED
       |
       v
RCA EXECUTED
       |
       v
ROOT CAUSE RANKED
       |
       v
EVIDENCE DISPLAYED
       |
       v
INCIDENT RESOLVED
```

---

# 20. Example Use Case

## UC-01 — Automatic Root-Cause Detection

### Actor

Developer / Researcher

### Preconditions

- TraceMind is running.
- Target services are registered.
- Telemetry collection is operational.
- An anomaly model has been configured.

### Normal Flow

1. The target application operates normally.
2. Telemetry is continuously collected.
3. A fault occurs in PostgreSQL.
4. PostgreSQL response latency increases.
5. Payment Service experiences increased latency.
6. Order Service experiences increased latency.
7. The anomaly engine identifies abnormal telemetry.
8. TraceMind creates an incident.
9. The dependency engine identifies affected dependency paths.
10. RCA evaluates candidate services.
11. PostgreSQL receives the highest root-cause score.
12. The dashboard displays PostgreSQL as the probable root cause.
13. Supporting telemetry and propagation evidence are displayed.

### Postconditions

The incident and RCA result are stored for later inspection.

---

# 21. Example Experiment

Consider the dependency chain:

```text
Gateway
   |
   v
Checkout
   |
   v
Payment
   |
   v
PostgreSQL
```

At:

```text
14:32:00
```

database latency is artificially introduced.

Telemetry may show:

```text
14:32:04 PostgreSQL latency anomalous
14:32:09 Payment latency anomalous
14:32:15 Checkout latency anomalous
14:32:21 Gateway latency anomalous
```

Anomaly scores:

```text
PostgreSQL      0.93
Payment         0.87
Checkout        0.78
Gateway         0.64
```

Baseline RCA may select PostgreSQL because it has the highest anomaly score.

In a more complicated case, however, a downstream service may exhibit a stronger anomaly than the root cause.

The dependency-aware algorithm should use:

```text
anomaly magnitude
+
temporal precedence
+
dependency relationships
```

to improve localization.

---

# 22. December Evaluation Minimum Viable Scope

Because the project team must simultaneously learn distributed systems and machine learning, the first academic evaluation should target a deliberately limited system.

The December milestone should preferably demonstrate:

```text
3–4 service distributed application

        +

Docker-based execution

        +

OpenTelemetry instrumentation

        +

metrics collection

        +

distributed tracing

        +

4 controlled fault types

        +

basic anomaly detector

        +

basic dependency-aware RCA

        +

simple incident dashboard
```

The system does **not** need Kafka, Kubernetes, GNNs, transformers, or LLMs at this stage.

---

# 23. Phase-Wise Development Scope

## Phase 1 — Foundation

Target:

```text
Distributed test application
Docker environment
telemetry
basic dashboard
```

---

## Phase 2 — Failure Dataset

Target:

```text
fault injection
experiment manager
data collection
ground-truth labels
```

---

## Phase 3 — Basic Intelligence

Target:

```text
statistical baseline
classical ML anomaly detector
incident detection
```

---

## Phase 4 — Root Cause Analysis

Target:

```text
dependency graph
temporal analysis
root-cause ranking
baseline comparisons
```

---

## Phase 5 — Research

Target:

```text
controlled experiments
quantitative evaluation
proposed RCA method
research paper/results
```

---

## Phase 6 — Advanced Features

Optional:

```text
Kafka
Kubernetes
time-series deep learning
Graph Neural Networks
multimodal logs + metrics + traces
LLM explanations
```

---

# 24. Acceptance Criteria

TraceMind shall be considered to have achieved its core implementation objectives when all of the following conditions are satisfied.

### AC-001

At least three communicating services can be executed in the test environment.

### AC-002

The system successfully collects telemetry from those services.

### AC-003

Distributed requests can be represented as traces.

### AC-004

TraceMind can reconstruct or maintain basic service dependencies.

### AC-005

At least four controlled fault scenarios can be executed.

### AC-006

Fault experiments generate labelled telemetry.

### AC-007

At least one baseline anomaly detection technique is implemented.

### AC-008

At least one machine-learning-based anomaly detection technique is implemented.

### AC-009

The platform can identify anomalous services during at least some controlled fault scenarios.

### AC-010

At least one baseline RCA algorithm is implemented.

### AC-011

At least one dependency-aware RCA approach is implemented.

### AC-012

Predicted root causes can be compared against known experimental ground truth.

### AC-013

The dashboard displays incidents and probable root causes.

### AC-014

Experimental results can be quantitatively evaluated.

### AC-015

The proposed method is compared against at least one baseline.

---

# 25. Success Metrics

Project success should be measured using both engineering and research criteria.

## Engineering Metrics

Possible measurements include:

```text
telemetry ingestion latency
incident detection latency
RCA execution latency
number of monitored services
telemetry loss
dashboard response time
```

## ML Metrics

Possible measurements include:

```text
precision
recall
F1-score
false-positive rate
false-negative rate
```

## RCA Metrics

Important metrics include:

```text
Top-1 RCA Accuracy

Top-3 RCA Accuracy

Mean Reciprocal Rank

Mean Time to Detect

Mean Time to Localize Root Cause
```

---

# 26. Major Risks

## 26.1 Excessive Scope

### Risk

Attempting to implement too many technologies may prevent completion.

### Mitigation

Introduce new infrastructure only when required.

For example:

```text
Docker before Kubernetes
simple pipeline before Kafka
classical ML before deep learning
heuristic graph analysis before GNN
```

---

## 26.2 Insufficient ML Knowledge

### Risk

The team has limited prior machine-learning experience.

### Mitigation

Begin with:

```text
Pandas
scikit-learn
basic supervised learning
basic unsupervised learning
```

before introducing advanced neural architectures.

---

## 26.3 Insufficient Dataset

### Risk

ML models may perform poorly due to insufficient fault examples.

### Mitigation

Automate fault experiments and repeatedly generate controlled telemetry.

---

## 26.4 Unrealistic Research Claims

### Risk

The team may incorrectly interpret improved test-set results as proof of universal superiority.

### Mitigation

Clearly state:

```text
experimental environment
dataset limitations
fault categories
model assumptions
generalization limitations
```

in the final research report.

---

## 26.5 False Positives

### Risk

Normal workload fluctuations may trigger anomalies.

### Mitigation

Measure false-positive rates and include varied normal workloads in training and testing data.

---

## 26.6 Data Leakage

### Risk

Similar samples from the same experiment may occur in both training and testing sets, artificially increasing ML performance.

### Mitigation

Where possible, split datasets at the experiment/run level instead of randomly splitting individual telemetry windows.

---

# 27. Future Enhancements

Potential future research and engineering extensions include:

## Temporal Models

Use historical sequences rather than independent telemetry snapshots.

Potential approaches:

```text
LSTM
Temporal CNN
Transformer
```

---

## Graph Neural Networks

Represent the distributed system as:

```text
Nodes
= services

Edges
= dependencies

Node features
= telemetry
```

and train a graph model to identify root-cause nodes.

---

## Multimodal Analysis

Combine:

```text
Metrics
+
Traces
+
Logs
```

rather than relying on metrics alone.

---

## LLM-Assisted Explanation

A language model could generate human-readable incident explanations from verified RCA evidence.

Example:

```text
TraceMind detected elevated checkout latency.

The most likely root cause is PostgreSQL.

Evidence:
- database latency increased first;
- Payment Service depends directly on PostgreSQL;
- Payment latency increased nine seconds later;
- Checkout latency increased after Payment degradation.
```

Any such implementation should ground explanations in observed telemetry rather than allowing unrestricted generation.

---

## Predictive Failure Detection

Instead of detecting failures after they occur, future models could attempt to estimate:

> "Is the system likely to enter a failure state in the near future?"

---

## Automated Remediation

A later version could recommend actions such as:

```text
restart service
increase replica count
inspect database pool
disable failing dependency
scale worker capacity
```

Execution of remediation should remain human-approved unless strong safety mechanisms are developed.

---

## Kubernetes Deployment

The experimental environment may eventually be migrated from Docker Compose to Kubernetes to study:

```text
replicas
autoscaling
service discovery
pod failures
resource limits
orchestration
```

---

## Streaming Architecture

If telemetry volume warrants it, asynchronous streaming infrastructure may be introduced:

```text
Services
    |
    v
OpenTelemetry
    |
    v
Kafka
    |
    +----------+
    |          |
    v          v
Storage    Analysis Workers
```

---

# 28. Proposed Final Research Contribution

A realistic final research contribution for TraceMind would be:

> **A dependency-aware root-cause localization approach that combines machine-learning-generated anomaly scores, temporal anomaly information, and distributed service dependency relationships to identify probable root causes of failures in microservice-based applications.**

The contribution should be experimentally evaluated against simpler baselines.

An extended research contribution may additionally investigate whether:

```text
metrics only

vs.

metrics + temporal information

vs.

metrics + dependency information

vs.

metrics + traces + dependency information
```

produce statistically or practically different RCA performance.

---

# 29. Requirement Priorities

Requirements should be classified using three levels.

## MUST

Required for the core project:

```text
distributed test application
telemetry collection
metrics
traces
fault injection
experiment tracking
anomaly detection
basic ML
dependency graph
RCA
dashboard
research evaluation
```

## SHOULD

Strongly desired:

```text
automatic dependency discovery
historical incident analysis
model versioning
dataset export
multiple ML algorithms
multiple RCA baselines
```

## COULD

Stretch features:

```text
Kafka
Kubernetes
GNN
LSTM
Transformers
LLMs
automatic remediation
cloud deployment
log-based multimodal RCA
```

---

# 30. Requirement Traceability Summary

| Objective | Key Requirements |
|---|---|
| Monitor distributed application | FR-SVC, FR-MET, FR-TRC |
| Understand architecture | FR-GRF |
| Generate failures | FR-FLT |
| Produce research data | FR-EXP, FR-DAT |
| Detect abnormal behaviour | FR-ANM |
| Identify incidents | FR-INC |
| Find probable root cause | FR-RCA |
| Learn and evaluate ML | FR-ML |
| Explain system behaviour | FR-RCA-008, NFR-EXP |
| Present results | FR-UI |
| Perform research comparison | Section 11 |
| Ensure maintainability | NFR-MNT |
| Support future expansion | NFR-EXT, Section 27 |

---

# 31. Proposed Minimum Demonstration Scenario

The minimum successful live demonstration should be:

```text
1. Start distributed application.

2. Generate normal traffic.

3. Open TraceMind.

4. Show that all services are healthy.

5. Show live or recently collected telemetry.

6. Display the service dependency graph.

7. Inject a controlled database/network/service fault.

8. Observe telemetry changes.

9. TraceMind detects abnormal behaviour.

10. TraceMind creates an incident.

11. Multiple dependent services become affected.

12. RCA identifies the injected component as the probable root cause.

13. Dashboard displays:
      root cause
      affected services
      anomaly scores
      dependency path
      supporting evidence.

14. Compare prediction with known ground truth.
```

This demonstration represents the essential value proposition of TraceMind.

---

# 32. Final System Vision

The long-term TraceMind architecture can evolve toward:

```text
                        CLIENT TRAFFIC
                              |
                              v
                  +-----------------------+
                  | Distributed Application|
                  +-----------+-----------+
                              |
                    Logs / Metrics / Traces
                              |
                              v
                  +-----------------------+
                  | OpenTelemetry Layer   |
                  +-----------+-----------+
                              |
                              v
                  +-----------------------+
                  | Telemetry Pipeline    |
                  +-----------+-----------+
                              |
             +----------------+----------------+
             |                |                |
             v                v                v
        Data Store      Feature Engine    Trace Processor
             |                |                |
             +----------------+----------------+
                              |
                  +-----------+-----------+
                  |                       |
                  v                       v
           Anomaly Detection      Dependency Graph
                  |                       |
                  +-----------+-----------+
                              |
                              v
                     Root Cause Engine
                              |
                    +---------+---------+
                    |                   |
                    v                   v
             Incident Store       Evidence Engine
                    |                   |
                    +---------+---------+
                              |
                              v
                     TraceMind Dashboard
                              |
                              v
                Developer / Researcher
```

The project should evolve toward this architecture incrementally rather than attempting to implement every component from the beginning.

---

# 33. Conclusion

TraceMind is intended to serve simultaneously as:

```text
a distributed systems project
+
an observability platform
+
a machine-learning project
+
a controlled experimentation environment
+
a root-cause analysis research project
```

The project's primary engineering challenge is to reliably collect and correlate operational information from multiple interacting services.

Its primary machine-learning challenge is to distinguish normal system behaviour from abnormal behaviour.

Its primary research challenge is to determine whether combining telemetry, temporal behaviour, and service-dependency information improves root-cause localization.

The system shall therefore prioritize **measurable engineering and research results over unnecessary technological complexity**.

The success of TraceMind will not be determined by the number of technologies used, but by whether the team can demonstrate that:

> **a fault occurred, TraceMind observed its effects, identified how those effects propagated through the distributed system, and correctly estimated where the problem originated.**