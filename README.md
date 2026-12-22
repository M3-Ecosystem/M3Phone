<p align="center">
  <img src="./koler/src/main/ic_launcher-web.png" width="160" height="160" alt="M3Phone">
</p>

<h1 align="center">M3Phone</h1>

<p align="center">
  Français · <a href="#english">English</a>
</p>

---

## Français

M3Phone est une application Téléphone pour Android, dérivée de [Koler](https://github.com/Chooloo/koler). Elle remplace l'application d'appel du système : clavier, contacts, historique, appels entrants et en cours.

### Fonctions

**Appels**

- Balayage vers le haut pour répondre, vers le bas pour refuser (modifiable dans les réglages).
- Répondre ou raccrocher depuis l'écran verrouillé, sans déverrouiller le téléphone.
- Refuser un appel avec un SMS prêt à l'emploi.
- Retourner le téléphone pour couper la sonnerie (option).
- Appels en attente, permutation, fusion, choix de la carte SIM.
- Note par numéro, affichée pendant l'appel.

**Contacts et historique**

- Recherche au clavier par nom ou par numéro, tri et filtre des contacts.
- Historique groupé, libellés personnalisés, marquage comme spam.
- Numérotation rapide : un appui long sur une touche de 2 à 9.
- Widget de quatre favoris.

**Blocage**

- Blocage des numéros masqués et des numéros absents des contacts (options, désactivées par défaut).
- Gestion des numéros bloqués du système.
- Rappel d'un appel manqué une heure plus tard, depuis la notification.

**Données et réglages**

- Statistiques d'appels : nombre, durée, contacts les plus fréquents.
- Sauvegarde et restauration des réglages, de la numérotation rapide, des libellés et des notes.
- Thème clair, sombre ou système, icône adaptée aux thèmes d'Android.
- Langue : français ou anglais (Android 13 ou plus), sinon la langue du système.

### Installation

1. Ouvrir la page des [Releases](../../releases) et télécharger le dernier `M3Phone-v<version>.apk`.
2. Installer l'APK, en autorisant l'installation depuis cette source si Android le demande.
3. Ouvrir M3Phone et le choisir comme application Téléphone par défaut.
4. Accorder les autorisations demandées : téléphone, contacts, journal d'appels et notifications.

**Android 10 ou plus est nécessaire.**

**Laissez l'application Téléphone du système activée.** Android l'utilise toujours pour les appels d'urgence, même quand M3Phone est l'application par défaut.

### Mises à jour

Chaque version porte un numéro `1.8.<build>` et son numéro interne augmente à chaque build. Une nouvelle version s'installe par-dessus la précédente, sans désinstaller. Les APK sont tous signés avec la même clé.

### Compiler soi-même

Prérequis : JDK 21 et le SDK Android (plateforme 37).

```bash
./gradlew :koler:testDebugUnitTest      # tests unitaires
./gradlew :koler:assembleRelease        # APK de production
```

Sans clé de signature, l'APK de production n'est pas signé. Pour le signer, définir `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` et `KEY_PASSWORD`. Les variables `VERSION_NAME` et `VERSION_CODE` fixent la version.

L'intégration continue (`.github/workflows/android-ci-release.yml`) compile et teste chaque push sur la branche `M3phone`, puis publie l'APK signé dans une release. Elle lit la clé dans les secrets GitHub `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` et `KEY_PASSWORD`.

Le dossier `scripts/` contient un script pour rejouer les principaux scénarios d'appel sur un émulateur.

### Limites connues

- Pas d'enregistrement des appels : Android réserve l'accès à l'audio aux applications système.
- Le rappel d'appel manqué peut arriver avec un léger décalage et disparaît si le téléphone redémarre.
- La sauvegarde ne contient pas les numéros marqués comme spam.
- Le choix de la langue n'est pas disponible avant Android 13.
- Seuls le français et l'anglais sont complets ; les autres langues du projet d'origine peuvent avoir des textes manquants.

### Crédits et licence

M3Phone est un dérivé de [Koler](https://github.com/Chooloo/koler) par Chooloo. Les couleurs viennent du dépôt M3DesignSystem.

Ce projet est distribué sous licence [GNU GPLv3](LICENSE).

---

<a id="english"></a>

## English

M3Phone is a phone app for Android, derived from [Koler](https://github.com/Chooloo/koler). It replaces the system dialer: keypad, contacts, call history, incoming and ongoing calls.

### Features

**Calls**

- Swipe up to answer, down to decline (can be changed in settings).
- Answer or hang up from the lock screen without unlocking the phone.
- Decline a call with a ready-made text message.
- Flip the phone over to silence the ringer (option).
- Call waiting, swap, merge, SIM selection.
- A note per number, shown during the call.

**Contacts and history**

- Keypad search by name or number, contact sorting and filtering.
- Grouped history, custom labels, spam marking.
- Speed dial: long-press a key from 2 to 9.
- A widget with four favorites.

**Blocking**

- Blocking of hidden numbers and numbers not in your contacts (options, off by default).
- Management of the system's blocked numbers.
- Call-back reminder one hour after a missed call, from the notification.

**Data and settings**

- Call statistics: count, duration, most frequent contacts.
- Backup and restore of settings, speed dial, labels and notes.
- Light, dark or system theme, and an icon that follows Android's themed icons.
- Language: French or English (Android 13 or later), otherwise the system language.

### Installation

1. Open the [Releases](../../releases) page and download the latest `M3Phone-v<version>.apk`.
2. Install the APK, allowing installs from this source if Android asks.
3. Open M3Phone and set it as the default phone app.
4. Grant the permissions it asks for: phone, contacts, call log and notifications.

**Android 10 or newer is required.**

**Keep the system phone app enabled.** Android always uses it for emergency calls, even when M3Phone is the default phone app.

### Updates

Each version is numbered `1.8.<build>` and its internal number increases with every build. A new version installs over the previous one without uninstalling. All APKs are signed with the same key.

### Building it yourself

Requirements: JDK 21 and the Android SDK (platform 37).

```bash
./gradlew :koler:testDebugUnitTest      # unit tests
./gradlew :koler:assembleRelease        # release APK
```

Without a signing key, the release APK is unsigned. To sign it, set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. The `VERSION_NAME` and `VERSION_CODE` variables set the version.

Continuous integration (`.github/workflows/android-ci-release.yml`) builds and tests every push to the `M3phone` branch, then publishes the signed APK in a release. It reads the key from the GitHub secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`.

The `scripts/` folder holds a script that replays the main call scenarios on an emulator.

### Known limitations

- No call recording: Android reserves access to call audio for system apps.
- The missed call reminder may arrive slightly late and is lost if the phone restarts.
- The backup does not include numbers marked as spam.
- Language selection is not available before Android 13.
- Only French and English are complete; the other languages inherited from the original project may have missing texts.

### Credits and license

M3Phone is derived from [Koler](https://github.com/Chooloo/koler) by Chooloo. Colors come from the M3DesignSystem repository.

This project is released under the [GNU GPLv3](LICENSE).
