# Forex Email Parser

Application CLI pour parser les emails de trading forex et extraire les informations de trade au format JSON.

## 🚀 Quick Start avec Docker

### Exécution simple (sans git clone)

**1. Créer un dossier pour vos fichiers emails**
```bash
mkdir emails
cd emails
```

**2. Placer vos fichiers .txt dans ce dossier**

**3. Exécuter le parser sur un fichier**

#### PowerShell (Windows)
```powershell
docker run --rm -v "${PWD}:/emails" hsamid/forexemailparser:latest /emails/votre-fichier.txt
```

#### Git Bash (Windows)
```bash
MSYS_NO_PATHCONV=1 docker run --rm -v "$(pwd):/emails" hsamid/forexemailparser:latest /emails/votre-fichier.txt
```

#### Linux/macOS
```bash
docker run --rm -v "$(pwd):/emails" hsamid/forexemailparser:latest /emails/votre-fichier.txt
```

### Mode daemon (pour exécuter plusieurs fichiers)

**1. Démarrer le container en mode daemon**

PowerShell:
```powershell
docker run -d --name emailparser -v "${PWD}:/emails" hsamid/forexemailparser:latest daemon
```

Git Bash (Windows):
```bash
MSYS_NO_PATHCONV=1 docker run -d --name emailparser -v "$(pwd):/emails" hsamid/forexemailparser:latest daemon
```

Linux/macOS:
```bash
docker run -d --name emailparser -v "$(pwd):/emails" hsamid/forexemailparser:latest daemon
```

**2. Exécuter le parser (autant de fois que nécessaire)**
```bash
docker exec emailparser emailparser /emails/fichier1.txt
docker exec emailparser emailparser /emails/fichier2.txt
docker exec emailparser emailparser /emails/fichier3.txt
```

**3. Arrêter le container**
```bash
docker stop emailparser
docker rm emailparser
```

## 📊 Exemple de sortie

```json
{
  "reference": "624916332",
  "tradeDate": "2021-08-03",
  "symbol": "EURCNH",
  "currency": "CNH",
  "amount": 300864.14,
  "amountCounterValue": 39188.54,
  "rate": 7.67735,
  "valueDate": "2021-08-05"
}
```

## 📝 Format d'email attendu

```
Subject:
Trade Confirmation - Reference 624916332

Body:
OUR REF: 624916332
FOREX DD: 03/08/2021
VALUE DATE: 05/08/2021
WE SELL: EUR 39,188.54
WE BUY: CNH 300,864.14
RATE: 7.67735
```

## 🔧 Développement local

### Prérequis
- Java 21
- Maven 3.6+

### Compilation
```bash
mvn clean package
```

### Utilisation locale
```bash
# Windows
.\emailparser.bat path/to/email.txt

# Unix/Linux/macOS
chmod +x emailparser.sh
./emailparser.sh path/to/email.txt
```

### Build Docker
```bash
docker build -t hsamid/forexemailparser:latest .
```

## 🏗️ Architecture

Le projet suit une architecture hexagonale avec :
- **Domain** : Modèles métier et services
- **Application** : Cas d'usage et ports
- **Infrastructure** : Adaptateurs (CLI, REST, etc.)

## 🧪 Tests
```bash
mvn test
```

## 🔗 Liens
- [GitHub Repository](https://github.com/hamza00111/forexemailparser)
- [Docker Hub](https://hub.docker.com/repository/docker/hsamid/forexemailparser)
