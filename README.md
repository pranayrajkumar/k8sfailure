# Kubernetes CrashLoopBackOff Simulation with Jenkins CI/CD

This project simulates a real-world Kubernetes production incident using Jenkins, Slack, and GitHub — all fully Dockerized. It deploys a broken Kubernetes workload (`CrashLoopBackOff` error), notifies via Slack, and expects the user to push a fix to trigger a green pipeline.

---

## 📁 Project Structure

```
.
jenkins-dockerized-bootstrap/
├── Dockerfile                 # Builds Jenkins image with all tools
├── docker-compose.yml         # Spins up Jenkins + mounts volumes
├── plugins.txt                # Pre-installs essential Jenkins plugins
├── casc.yaml                  # Jenkins Config-as-Code setup
├── init.groovy.d/basic.groovy # Initializes Jenkins secrets/tools at startup
├── config.xml                 # Sets Jenkins base config
├── start.sh / destroy.sh      # One-command setup and teardown scripts
├── .env.example               # Template for Jenkins credentials + webhook

k8s-prod-incident-demo/
├── deployment.yaml            # Broken Kubernetes deployment — triggers CrashLoopBackOff
├── Jenkinsfile                # CI/CD pipeline to build, test, deploy
├── deploy.sh                  # Applies Kubernetes manifests via kubectl

kubeconfig-for-jenkins.yaml    # Kubeconfig Jenkins uses to connect to your K8s cluster
CHANGELOG.md                   # Track changes across simulation versions

```

---

## 🧰 Prerequisites

- Docker Desktop with Kubernetes enabled **or** Minikube
- `kubectl` installed and configured to access your cluster
- GitHub personal access token (PAT)
- Slack app token (with `chat:write` scope)
- Docker & Docker Compose installed

---

## ✅ Manual Setup Steps

### 1. 🔧 Clone This Repo

```bash
git clone https://github.com/your-org/k8s-prod-incident-demo.git
cd k8s-prod-incident-demo/jenkins-dockerized-bootstrap
```

---

### 2. 🔐 Create `.env` File

Copy the `.env.example` and fill in your secrets:

```bash
cp .env.example .env
```

```
GITHUB_TOKEN=ghp_...
SLACK_TOKEN=xoxb-...
```

---

### 3. 📦 Build Jenkins Stack

```bash
./start.sh
```

This will:
- Build the Jenkins Docker image
- Install plugins
- Apply Jenkins Configuration-as-Code (JCasC)
- Launch Jenkins on `http://localhost:8080`

Login:
```
Username: admin
Password: admin
```

---

### 4. 🔧 Configure Jenkins Credentials

In the Jenkins UI:
- Go to: **Manage Jenkins → Credentials → Global**
- Add:
  - `github-access` as **"Username + Password"**
    - Username: `oauth2`
    - Password: `GITHUB_TOKEN`
  - `slack-token-id` as a **Secret Text**
    - Value: `SLACK_TOKEN`

---

### 5. 📂 Connect the Jenkins Job

You can create a **Multibranch Pipeline** or a freestyle project that uses `jenkins-prod-incident-demo/Jenkinsfile`.

Use this Git URL:
```bash
https://github.com/<your-username>/k8s-prod-incident-demo.git
```

---

### 6. 📡 Slack Setup (Optional)

Use your Slack Webhook or Bot Token:
- Add bot to a channel like `#devops-alerts`
- Make sure Jenkins can post using `chat:write` scope

---

### 7. 🧪 Run the Pipeline

- Trigger the job
- It will apply `deployment.yaml` with a **bad image tag**
- Kubernetes will show `CrashLoopBackOff`
- Slack alert will be sent
- You fix the YAML and `git push`
- Jenkins will redeploy and post success in Slack

---

### 8. 🧹 Teardown

```bash
./destroy.sh
```

Removes all Jenkins volumes and containers.

---

## 🚨 Simulated Error

Initial container image:
```yaml
image: nginx:thisdoesnotexist
```

Expected error in pipeline:

```
CrashLoopBackOff — Awaiting fix.
```

---

## 📘 Notes

- Jenkins container uses `kubectl` installed at build time
- `kubeconfig-for-jenkins.yaml` has embedded certs to avoid host path issues
- Slack token is injected securely via Jenkins credentials

---

## 📌 Troubleshooting

| Symptom | Fix |
|--------|------|
| `kubectl: not found` | Make sure Dockerfile installs `kubectl` |
| `CrashLoopBackOff not detected` | Ensure selector `app=crash-app` matches |
| `403 GitHub error` | Verify token scope includes `repo` |
| Slack not sending | Check bot token + channel membership |

---

## 🏁 You're Ready!

Now you're simulating real production-grade incident debugging in a DevOps workflow.