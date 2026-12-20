[English](USER_GUIDE_en.md) | [简体中文](USER_GUIDE_zh-CN.md) | [繁體中文](USER_GUIDE_zh-TW.md) | **Français** | [Deutsch](USER_GUIDE_de.md) | [Español](USER_GUIDE_es.md) | [हिन्दी](USER_GUIDE_hi.md)

# Guide d'utilisation de Write & Learn (v1.1.0)

> **Une application Android 100 % hors ligne pour tablettes, dédiée à l'écriture manuscrite en anglais, au recopiage de textes et à la dictée par répétition espacée.**  
> Sans publicité · Sans compte · Aucune donnée personnelle envoyée · Gratuite et Open Source

---

## 1. Présentation et points forts

**Write & Learn** transforme votre tablette Android en un cahier d'écriture numérique et un studio de dictée totalement autonomes :

- **100 % hors ligne & sans publicité** : aucune connexion requise, aucun traqueur, aucun abonnement. Vos tracés, listes importées et historiques restent exclusivement sur votre appareil.
- **Canevas S Pen à 4096 niveaux de pression** : mise en cache bitmap hors écran et lissage quadratique de Bézier pour une écriture fluide et nette. Prend en charge l'effacement via le bouton latéral/gomme du stylet, l'aperçu au survol et l'option **S Pen seul (rejet de paume)** (désactivable en un geste pour écrire au doigt ou avec un stylet capacitif).
- **Dictée scientifique FSRS v4.5** : planifie vos révisions selon l'algorithme FSRS v4.5 et corrige vos réponses manuscrites entièrement hors ligne grâce à Google ML Kit Digital Ink Recognition.
- **Synthèse vocale neuronale Piper hors ligne** : intègre directement 4 voix anglaises américaines naturelles (`Lessac`, `Kristin`, `Bryce`, `Joe`) dans l'APK pour écouter chaque mot ou phrase sans connexion.
- **7 langues d'interface avec changement instantané sans redémarrage** : passez librement entre `English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español` et `हिन्दी` (ou **Suivre le système**) tout en conservant vos tracés actifs et la page en cours.

---

## 2. Configuration requise, installation et mise à jour depuis la v1.0.0

### Configuration matérielle et logicielle
- **OS minimum** : Android 9.0 (API 28) ou supérieur, architecture `arm64-v8a`.
- **Compatible Android 15/16** : alignement des pages mémoire 16 Ko intégré.
- **Matériel recommandé** : tablette Android de 10 pouces ou plus — optimisée et testée sur **Samsung Galaxy Tab** avec **S Pen** (ex. Galaxy Tab S9 FE).
- **Écriture au doigt ou stylet capacitif** : ouvrez **Réglages → Écriture et apparence** et désactivez **S Pen seul (rejet de paume)** pour écrire au doigt ou avec un stylet standard.

### Installation et mise à jour sans perte depuis la v1.0.0
1. Téléchargez `WriteAndLearn-Public-v1.1.0.apk` et vérifiez si souhaité son empreinte via `WriteAndLearn-Public-v1.1.0.apk.sha256.txt`.
2. Installez l'APK (autorisez l'installation depuis des sources inconnues si Android le demande).
3. **Mise à jour depuis la v1.0.0** : installez directement par-dessus votre version existante de **Write & Learn** (`com.writeandlearn.app`) **sans désinstaller** au préalable. Vos progrès, tracés, packs personnalisés et courbes FSRS sont **préservés à 100 %**, sans dupliquer le cahier intégré de 52 pages.

---

## 3. Démarrage rapide : changer la langue de l'application

**Write & Learn** propose **7 langues intégrées** (`English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español`, `हिन्दी`) ainsi que **Suivre le système**.

Deux accès permettent de changer de langue à tout moment :
1. **Sélecteur rapide en barre supérieure** : touchez l'icône globe + badge de langue (`EN` / `简` / `繁` / `FR` / `DE` / `ES` / `हिं`) à côté de **Langue**, en haut à droite.
2. **Menu des réglages** : allez dans **Réglages → Écriture et apparence → Langue de l'app → Choisir la langue** (ou **Suivre le système**).

### Comportement et compatibilité
- **Basculement instantané sans redémarrage** : la langue change immédiatement sans relancer l'application ; les traits déjà dessinés sur le canevas et la page ouverte restent intacts, tandis que les bandeaux d'état, messages vocaux, diagnostics de dictée et aperçus d'intervalles FSRS se mettent à jour en temps réel.
- **Synchronisation système** : synchronisation bidirectionnelle avec les « Langues des applications » sous Android 13+, et sauvegarde locale automatique sous Android 9–12.
- **Cahier intégré localisé** : le *Cahier Alphabet, Chiffres & Symboles (Aa–Zz)* adapte dynamiquement son titre, ses sections et l'ensemble de ses 52 pages de conseils dans la langue sélectionnée.

---

## 4. Guide des cinq modules principaux

La barre supérieure donne un accès direct à **Accueil**, **Tracer**, **Dictée**, **Textes**, **Réglages**, **Langue** et **Quitter**.

### 4.1 Écran d'accueil (`Bibliothèque`)
Quatre compteurs en temps réel résument votre avancement :
- **Nouveaux** : éléments non encore étudiés.
- **À réviser** : éléments arrivés à échéance aujourd'hui selon FSRS.
- **À revoir** : éléments difficiles nécessitant un renforcement ciblé.
- **Aujourd'hui** : total d'éléments pratiqués dans la journée.

**Actions principales :**
- **Revoir** (barre supérieure) : lance immédiatement une session dédiée aux mots difficiles ou à réviser.
- **Importer** : ouvre l'assistant d'importation multi-format.
- **Cartes de la bibliothèque** : chaque pack affiche trois accès directs — **Tracer**, **Dictée** et **Copier**.
- **Protection du cahier intégré** : le *Cahier Alphabet, Chiffres & Symboles (Aa–Zz)* (52 pages couvrant `A–Z`, `a–z`, paires proches, chiffres `0–9`, ponctuation et pangrammes) est épinglé de façon permanente et protégé contre toute suppression accidentelle. Vos packs importés peuvent être supprimés à tout moment.

### 4.2 Entraînement au tracé (`Tracer`)
- **Marque-page automatique** : mémorise la dernière page pratiquée dans chaque cahier.
- **Lecture vocale (`Lire`)** : écoute hors ligne avec les 4 voix neuronales Piper (`Lessac`, `Kristin`, `Bryce`, `Joe`).
- **6 polices manuscrites (`Police`)** : *Andika* (script standard), *Patrick Hand*, *Kalam*, *Caveat*, *Dancing Script* (cursive) et *Indie Flower*.
- **4 styles de papier (`Papier`)** : **4 lignes** (avec ligne de base rouge anglaise), **Ligné**, **Pointillé** et **Vierges**.
- **Barre d'outils inférieure** :
  - **4 couleurs d'encre** : changement rapide de couleur.
  - **Gomme** : effacez manuellement ou instantanément avec le bouton latéral / la gomme du S Pen.
  - **Annuler** & **Effacer** : revenez en arrière ou videz la page active.
  - **Réglages** : ajustez **l'opacité du modèle (`0 %–60 %`)**, **la taille de police (`28–78 sp`)**, **l'épaisseur du trait (`3–16 px`)**, ou saisissez un **texte anglais personnalisé** à tracer immédiatement.

### 4.3 Dictée scientifique FSRS (`Dictée`)
- **Priorité FSRS v4.5** : ordonne automatiquement les éléments **À réviser**, **À revoir** et **Nouveaux** pour optimiser la rétention.
- **Commandes de dictée** :
  - **Lire** : réécouter le mot ou la phrase cible.
  - **Exemple** : afficher ou écouter la phrase d'exemple en contexte.
  - **Indice** / **Masquer** : afficher ou masquer les aides visuelles.
  - **Vérifier** : évaluer votre écriture hors ligne via Google ML Kit Digital Ink.
- **Carte de diagnostic et correction manuelle** :
  - Après **Vérifier**, une fiche de diagnostic compare caractère par caractère votre tracé et la réponse attendue.
  - Si votre réponse était correcte malgré une petite ambiguïté de reconnaissance, touchez **J'ai bon** pour valider manuellement.
- **Évaluation en 4 niveaux avec aperçu d'intervalle** : choisissez **À revoir**, **Difficile**, **Bien** ou **Facile** ; chaque bouton affiche l'intervalle exact calculé par FSRS v4.5.

### 4.4 Cahier de textes et sous-titres (`Textes`)
Conçu pour les longs textes, notes bilingues, dialogues de films et paroles de chansons :
- **Reprise automatique** : enregistre votre position dans les textes longs.
- **Tiroir de sommaire** : accédez directement à n'importe quelle phrase ou section.
- **Basculer Calque / Libre** : alternez entre **Calque** (modèle semi-transparent sous la plume) et **Libre** (copie sur papier libre avec référence en haut).
- **Import rapide** : importez directement vos fichiers `.txt`, `.srt` ou `.lrc` depuis la barre d'outils.

### 4.5 Importer des contenus personnalisés (`Importer`)
Accessible depuis **Bibliothèque → Importer**, **Textes → Importer** ou **Réglages → Reconnaissance et packs**. L'application utilise le sélecteur de fichiers système **SAF (Storage Access Framework)** — **aucune permission d'accès global au stockage n'est demandée** — et permet aussi de coller du texte directement.

- **5 formats pris en charge** :
  - **`.json`** : packs structurés avec champs optionnels `translation`, `phonetic`, `exampleSentence`, `note`, `cefrLevel` (ou tableaux de chaînes simples).
  - **`.txt`** : lignes bilingues séparées par `|`, `｜` ou `Tab`, ou paragraphes anglais découpés automatiquement en phrases.
  - **`.csv`** : listes de vocabulaire tabulaires (avec ou sans en-tête).
  - **`.srt`** : sous-titres de films/séries — supprime minutages et balises HTML et sépare proprement les lignes bilingues.
  - **`.lrc`** : paroles synchronisées — supprime les horodatages `[00:12.34]`.
- **Encodage et parsing multilingue améliorés** :
  - Détection automatique **UTF-8** et **GB18030**.
  - Les titres et descriptions par défaut s'adaptent automatiquement à la langue active de l'interface.
  - Séparation intelligente des lignes bilingues prenant en charge le **chinois, japonais, coréen, hindi (devanagari)** ainsi que les traductions accentuées en **français, allemand et espagnol**.

---

## 5. Centre de réglages (`Réglages`)

- **Écriture et apparence** :
  - **3 thèmes visuels** : **Atelier doux**, **Blanc pur** et **Bleu encre**.
  - **S Pen seul (rejet de paume)** : activez pour le S Pen ou désactivez pour écrire au doigt / stylet capacitif.
  - **Langue de l'app** : choisissez parmi les 7 langues ou **Suivre le système**.
- **Voix et lecture** :
  - Choisissez parmi les 4 voix neuronales Piper hors ligne (`Lessac`, `Kristin`, `Bryce`, `Joe`), ajustez la vitesse de **`0,60x` à `1,25x`**, avec repli automatique sur la synthèse système si besoin.
- **Reconnaissance et packs** :
  - **Vérifier** : téléchargez ou vérifiez le modèle hors ligne ML Kit `en-US` (~20 Mo) et gérez vos packs personnalisés.

---

## 6. Foire aux questions (FAQ)

- **Q : Pourquoi une connexion est-elle demandée la première fois pour la dictée ?**  
  **R :** La correction manuscrite repose sur le modèle ML Kit `en-US` (~20 Mo), non inclus dans l'APK pour préserver sa taille. Touchez **Vérifier** une seule fois dans **Réglages** (avec Internet) ; l'application fonctionnera ensuite à 100 % hors ligne.
- **Q : Je n'arrive pas à écrire avec mon doigt ou un stylet ordinaire. Que faire ?**  
  **R :** L'option **S Pen seul (rejet de paume)** est activée par défaut. Ouvrez **Réglages → Écriture et apparence** et désactivez-la.
- **Q : Faut-il télécharger les voix hors ligne séparément ?**  
  **R :** Non. Les 4 voix neuronales Piper (`Lessac`, `Kristin`, `Bryce`, `Joe`) sont déjà intégrées dans l'APK.
- **Q : Pourquoi l'application ne demande-t-elle pas l'accès global aux fichiers ?**  
  **R :** Pour protéger votre vie privée, **Write & Learn** utilise uniquement le sélecteur système SAF afin de lire exclusivement le fichier que vous sélectionnez lors de l'import.
- **Q : La mise à jour depuis la v1.0.0 ou le changement de langue efface-t-il mes progrès ?**  
  **R :** Jamais. La mise à jour par-dessus la `v1.0.0` (`com.writeandlearn.app`) et le passage d'une langue à l'autre conservent 100 % de vos progrès, tracés, planifications FSRS et packs importés, sans dupliquer le cahier intégré.

---

## 7. Confidentialité et licences open source

- **Zéro télémétrie** : `android.permission.INTERNET` sert uniquement au téléchargement optionnel du modèle ML Kit `en-US`. Aucune publicité, aucune analyse, aucune synchronisation cloud.
- **Crédits open source** : code source sous licence **MIT**. Propulsé par Sherpa-ONNX, ONNX Runtime, eSpeak NG, Piper TTS (le jeu de données `en_US-lessac-medium` inclus est réservé à un usage éducatif gratuit et non commercial), 6 polices SIL OFL 1.1, FSRS v4.5, Kotlin / Android Jetpack et Google ML Kit. Consultez `THIRD_PARTY_NOTICES.md` dans le dépôt.
