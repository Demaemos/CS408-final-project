# Loose Cannon Games

Loose Cannon Games is a Spring Boot 4 website built with Java 21, Thymeleaf, and JPA. The development profile uses an in-memory H2 database; production uses MySQL.

## Prerequisites

- JDK 21 or newer
- Git
- Bash to run the provided `.sh` scripts (Git Bash or WSL on Windows)

## Run locally

Clone the repository and start the application from its root:

```bash
git clone https://github.com/Demaemos/CS408-final-project.git
cd CS408-final-project
./start.sh
```

`start.sh` checks Java, downloads dependencies, compiles the project, and starts the `dev` profile on port 8080. No local database setup is needed. Open <http://localhost:8080>.

The development admin login is **admin** / **admin-dev-password**. This is a throwaway local account; never use this password in production.

To run tests:

```bash
./mvnw test
```

To smoke-test a running local or deployed site:

```bash
./smoke-test.sh http://localhost:8080
```

The script checks key public pages, confirms an unknown URL returns 404, and confirms an anonymous request to `/admin` does not return 200.

## Pages and features

- Home, game listings and details, news, careers, and contact/support
- Account registration, login, and profile management
- Game comments and support-ticket submission
- Admin dashboard for managing games, news, job postings, applications, and support tickets

## Deploy to AWS EC2

The following are recommended settings for a small class project deployment; select the current matching Ubuntu image in your AWS region:

| EC2 setting | Value |
|---|---|
| AMI | Ubuntu Server 24.04 LTS (64-bit x86) |
| Instance type | `t2.micro` |
| Root disk | 8 GiB, `gp3` |
| Security group | Inbound TCP 22 from **My IP** and TCP 80 from `0.0.0.0/0`; do not open port 8080 |
| Allow HTTP traffic from the internet | set as True |
| Key pair | Create/download a new RSA `.pem` key pair and keep it private |

Create and launch the EC2 instance with these settings. Note its public IPv4 address. Connect from your computer (replace the placeholders):

```bash
ssh -i <PATH-TO-PEM> ubuntu@<PUBLIC-IP>
```

First copy the `deploy/` folder to the server; `setup-ec2.sh` needs its neighboring `LCG.service` file:

```bash
scp -i <PATH-TO-PEM> -r deploy ubuntu@<PUBLIC-IP>:/home/ubuntu/
```

On the server, install/configure MySQL, nginx, and the systemd service:

```bash
cd /home/ubuntu
sudo bash deploy/setup-ec2.sh
```

Set the production admin password in `/etc/lcg/app.env` **before the first application start**. On the EC2 host, edit the file and add a strong, unique password:

```bash
sudoedit /etc/lcg/app.env
```

Add:

```text
LCG_ADMIN_PASSWORD=<YOUR-STRONG-UNIQUE-PASSWORD>
```

Save the file, then from your local repository deploy the application (the deploy script runs tests, builds the JAR, copies the service file, restarts the service, and checks its health):

```bash
./deploy/deploy.sh -h <PUBLIC-IP> -i <PATH-TO-PEM>
```

The initial deploy starts the app and seeds the `admin` account using `LCG_ADMIN_PASSWORD`. Changing this environment value after that account has already been created does not change the stored password. Keep `/etc/lcg/app.env` private; the setup script restricts it to root.

### Verify deployment and reboot

From your local repository, run the smoke test against the public HTTP address:
```bash
./smoke-test.sh http://<PUBLIC-IP>
```

To verify services start after an instance reboot, connect to EC2 and reboot:

```bash
ssh -i <PATH-TO-PEM> ubuntu@<PUBLIC-IP>
sudo reboot
```

Wait for the instance to become reachable again, reconnect, and check the services:

```bash
ssh -i <PATH-TO-PEM> ubuntu@<PUBLIC-IP>
sudo systemctl is-active LCG nginx mysql
curl -i http://localhost/api/health
```

All three services should report `active`, and the health request should succeed. Run the smoke test again from your local repository to check the public site after reboot.

## Troubleshooting

- **Browser says `https://` refused the connection:** this setup configures HTTP only. Use `http://<PUBLIC-IP>`; HTTPS requires a domain name and TLS configuration not included here.
- **A 502 appears just after deployment:** the application may still be starting. Wait briefly, then check `sudo systemctl status LCG` and `sudo journalctl -u LCG -n 100 --no-pager` on EC2. Confirm MySQL is active and `/etc/lcg/app.env` contains the production datasource settings.
- **`bad interpreter` or `$'\r': command not found`:** a shell script has Windows CRLF line endings. In VS Code, change the file's line ending from `CRLF` to `LF`, save, and rerun it in Bash. The `.sh` scripts must use LF.
- **SSH times out:** confirm the security group's port 22 rule allows your current public IP and that you are using the matching private key.
