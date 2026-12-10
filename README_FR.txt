RHALISS CRAFT v6.3 - le jeu de Rhaliss

JEUX
- Ecran de choix : Voiture, Construire, Aventure, Parkour et Chrono (tous prets).
- CONSTRUIRE : un monde de blocs en 2D, genere au hasard et sauvegarde automatiquement
  (herbe, terre, pierre, sable, arbres, fleurs, grottes, diamants).
  Barre de 8 blocs : planches, briques, pierre, terre, verre, sable, torche, fleur.
  Cycle jour / nuit avec lucioles ; les torches eclairent la nuit et les grottes.
  Poules, cochons et moutons gentils : on peut les caresser (coeurs et petits sons).
  Les diamants trouves sous terre vont dans la meme banque que la Voiture (pour le garage).
  Aucun monstre, aucun degat, on ne peut pas mourir.
- Voiture : 5 mondes, diamants, creepers, TURBO, garage de 5 voitures, sons et musique.
- Mode "Facile" (active par defaut) : 5 coeurs, voiture plus lente, virages plus doux.
  On peut le couper dans le menu Voiture.

COMMANDES
- Tablette / telephone : boutons a l'ecran. Construire : toucher un bloc = le casser,
  toucher le vide = poser le bloc choisi (on peut glisser le doigt pour en casser/poser plusieurs),
  toucher un animal = le caresser, toucher la barre en bas = changer de bloc.
- Fire Stick (telecommande) : fleches gauche/droite = tourner, bas = freiner,
  OK = TURBO, Play/Pause = pause, Retour = pause puis menu.
- CONSTRUIRE a la telecommande : fleches = marcher, haut = sauter, bas = bloc suivant,
  OK = mode "viser" (un cadre apparait). En mode viser : fleches = deplacer le cadre,
  OK = casser (si bloc) ou poser (si vide), Retour = revenir a la marche.
  Rembobiner / avance rapide = bloc precedent / suivant. Play/Pause = pause.
- CONSTRUIRE a la manette : stick/croix = marcher, A = viser puis casser/poser, B = viser/marcher,
  LB / RB = changer de bloc, Start = pause.
- Manette Bluetooth : croix ou stick gauche, A = turbo, Start = pause.
- Les boutons a l'ecran se cachent tout seuls quand on utilise telecommande ou manette.
- TELEPHONE EN MANETTE (comme Luna) : sur l'ecran des jeux, bouton "Manette" -> un QR code
  s'affiche. Le telephone (meme Wi-Fi que la TV) le scanne avec l'appareil photo, ouvre la page
  et devient une manette : croix = fleches, bouton orange = OK / turbo (pioche dans Construire),
  pause en haut a droite. Dans Construire, 3 boutons en plus : bloc precedent, viser, bloc suivant.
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

AVENTURE (nouveau en v4.0)
- 5 niveaux : Foret, Desert, Neige, Grotte, Chateau (boss : le Roi Creeper, 3 coups sur la tete).
- Gauche/droite pour marcher, saut = fleche haut / OK / bouton orange du telephone.
- Saute sur les monstres pour les battre. Ramasse les diamants, ouvre les coffres (+5), passe les drapeaux (sauvegarde + 1 coeur).
- Pas de game over : si plus de coeurs, on repart du dernier drapeau. Mode Facile : plus de coeurs, chute sans degat.
- 1 a 3 etoiles selon les diamants. Terminer un niveau debloque le suivant. Les diamants vont dans la banque (garage voiture).

PARKOUR (nouveau en v5.0)
- 6 parcours courts au-dessus de la lave : plateformes fixes, qui bougent, qui tombent, ressorts, drapeaux de sauvegarde.
- Memes commandes que l'Aventure. Tomber = on repart du dernier drapeau, sans perdre de coeur.
- Un chrono en haut ; 1 a 3 etoiles selon le temps. Le meilleur temps est garde. Finir un parcours debloque le suivant.

CHRONO (nouveau en v6.0)
- Choisis un des 6 parcours du Parkour, decompte 3-2-1-GO, puis cours le plus vite possible.
- Un fantome bleu rejoue ton meilleur temps. En haut : l'ecart (+0,8 s en rouge = en retard, -1,2 s en vert = en avance).
- Nouveau record = nouveau fantome (sauvegarde sur l'appareil). 1 a 3 etoiles selon l'objectif de temps.
- Tomber ramene au dernier drapeau, le chrono continue.

MANETTE TELEPHONE : JOYSTICK (v6.1)
- La manette a maintenant un joystick rond (a la place de la croix). Pousse vers le haut = sauter en Aventure et Parkour.
- Le bouton en haut (✚ / 🕹️) permet de revenir a la croix ou de reprendre le joystick. Le choix est memorise.

MISES A JOUR SANS DESINSTALLER (v6.3)
- L'appli est signee avec une cle fixe (app/rhaliss.keystore). Chaque nouvel APK s'installe PAR-DESSUS l'ancien, les sauvegardes sont gardees.
- Une seule fois : desinstaller l'ancienne version (signee avec une autre cle), puis installer la v6.3.
- Ne supprime pas le fichier rhaliss.keystore du depot, sinon il faudra desinstaller a nouveau.
