RHALISS CRAFT v2.2 - le jeu de Rhaliss

JEUX
- Ecran de choix : Voiture (pret). Construire, Aventure, Parkour, Chrono : bientot.
- Voiture : 5 mondes, diamants, creepers, TURBO, garage de 5 voitures, sons et musique.
- Mode "Facile" (active par defaut) : 5 coeurs, voiture plus lente, virages plus doux.
  On peut le couper dans le menu Voiture.

COMMANDES
- Tablette / telephone : boutons a l'ecran.
- Fire Stick (telecommande) : fleches gauche/droite = tourner, bas = freiner,
  OK = TURBO, Play/Pause = pause, Retour = pause puis menu.
- Manette Bluetooth : croix ou stick gauche, A = turbo, Start = pause.
- Les boutons a l'ecran se cachent tout seuls quand on utilise telecommande ou manette.
- TELEPHONE EN MANETTE (comme Luna) : sur l'ecran des jeux, bouton "Manette" -> un QR code
  s'affiche. Le telephone (meme Wi-Fi que la TV) le scanne avec l'appareil photo, ouvre la page
  et devient une manette : croix = fleches, bouton orange = OK / turbo, pause en haut a droite.
  Jusqu'a 4 telephones en meme temps. Aucune installation sur le telephone, pas d'internet utilise.
  Si le telephone affiche "connexion non securisee", c'est normal (reseau local) : continuer.
  La TV doit etre sur Wi-Fi/Ethernet du meme reseau que le telephone (pas en "reseau invite").

OBTENIR L'APK SANS ANDROID STUDIO
1. Cree un depot GitHub et envoie-y tout le contenu de ce dossier
   (y compris le dossier cache .github).
2. Onglet "Actions" > "Build APK" : la construction demarre toute seule (3 a 5 min).
3. L'APK est dans "Artifacts" (RhalissCraft-APK) ET dans "Releases" a droite du depot.

FIRE STICK AVEC DOWNLOADER
1. Sur la Fire Stick, installe l'appli "Downloader" (Amazon Appstore) et autorise
   "Installer des applis inconnues" pour Downloader (Parametres > Mon Fire TV > Options developpeur).
2. Dans Downloader, tape ce lien (remplace par ton compte et ton depot) :
   https://github.com/TON-COMPTE/TON-DEPOT/releases/download/latest/RhalissCraft.apk
3. Installe. Le jeu apparait dans les applis de la Fire Stick.
IMPORTANT : le depot doit etre PUBLIC pour que Downloader puisse telecharger le fichier
(il n'y a aucun secret dans ce jeu). Un depot prive ne marche pas avec Downloader.

SUR TABLETTE / TELEPHONE
Envoie RhalissCraft.apk sur l'appareil et ouvre-le (autorise "sources inconnues").

ANDROID STUDIO (optionnel)
File > Open > ce dossier, puis Build > Build APK(s). En ligne de commande : ./gradlew assembleDebug

Tout le jeu est dans app/src/main/assets/index.html.
