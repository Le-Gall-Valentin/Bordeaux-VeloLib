# TBM - Bordeaux VeloLib

Application Android Kotlin/Jetpack Compose permettant de consulter les stations VCub de Bordeaux Metropole, de rechercher une station, d'afficher son detail, de gerer des favoris, de trier par distance et de visualiser les stations sur une carte OpenStreetMap.

Le projet reprend les objectifs pedagogiques des TP successifs autour de Bordeaux VeloLib, mais avec une architecture plus propre, plus modulaire et plus proche des bonnes pratiques Android modernes.

## Sommaire

- [1. Objectif du projet](#1-objectif-du-projet)
- [2. Fonctionnalites](#2-fonctionnalites)
- [3. Stack technique](#3-stack-technique)
- [4. Source de donnees](#4-source-de-donnees)
- [5. Lancer le projet](#5-lancer-le-projet)
- [6. Architecture du projet](#6-architecture-du-projet)
- [7. MVVM dans ce projet](#7-mvvm-dans-ce-projet)
- [8. Flux de donnees](#8-flux-de-donnees)
- [9. Differences avec les TP et pourquoi c'est mieux](#9-differences-avec-les-tp-et-pourquoi-cest-mieux)
- [10. Choix de qualite du code](#10-choix-de-qualite-du-code)
- [11. Tests et verification](#11-tests-et-verification)
- [12. Limites volontaires](#12-limites-volontaires)

## 1. Objectif du projet

L'application a pour but de fournir une interface mobile moderne pour consulter les stations VCub de Bordeaux Metropole.

Elle permet de :

- visualiser les stations sous forme de liste
- rechercher une station
- trier la liste
- consulter des statistiques globales
- ajouter des stations en favoris
- consulter un ecran detail
- trier les stations par proximite grace a la geolocalisation
- afficher les stations sur une carte OpenStreetMap
- ouvrir un guidage externe vers une station

Le projet s'inscrit dans la progression des TP Compose / Retrofit / MVVM / Navigation / Geolocalisation / Cartographie.

## 2. Fonctionnalites

### Liste des stations

- chargement pagine des stations
- pull-to-refresh
- tri par nom, nombre de velos, nombre de places
- gestion des erreurs et etats de chargement
- affichage des badges d'etat et des indicateurs utiles

### Recherche

- recherche reactive
- debounce sur la saisie pour eviter les chargements inutiles
- recherche delegatee au repository et a l'API plutot que re-filtrage local d'une liste fixe

### Dashboard

- total de stations
- total de velos
- total de places libres
- nombre de stations actives
- nombre de stations indisponibles
- nombre de favoris

### Favoris

- persistance locale via DataStore
- favoris accessibles depuis la liste et l'ecran detail

### Detail station

- informations principales
- disponibilite
- localisation
- metadonnees utiles
- ouverture dans une application de cartographie externe

### Geolocalisation

- demande de permission runtime
- recuperation de la position actuelle
- tri "Pres de moi" base sur la distance
- affichage de la distance sur les cartes de station

### Carte

- integration OpenStreetMap avec `osmdroid`
- affichage des stations sous forme de marqueurs
- couleur des marqueurs selon l'etat de la station
- bouton de recentrage sur la position utilisateur
- navigation vers le detail au clic sur un marqueur
- bottom navigation `Liste / Carte`

## 3. Stack technique

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- ViewModel + StateFlow
- Kotlin Coroutines
- Retrofit
- DataStore Preferences
- Google Play Services Location
- OpenStreetMap via `osmdroid`
- Tests unitaires JUnit
- Tests UI Compose

## 4. Source de donnees

L'application utilise les donnees ouvertes de Bordeaux Metropole via l'API Opendatasoft.

Choix retenu :

- endpoint unique `explore v2.1`
- dataset `ci_vcub_p`
- recherche, tri, detail et tri par distance centralises sur cette meme API

Fichier cle :

- [VeloApi.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/data/remote/api/VeloApi.kt)

Ce choix est important : plutot que de melanger plusieurs versions de l'API, le projet passe entierement par la version recente `explore v2.1`, ce qui rend la couche data plus homogene et plus simple a maintenir.

## 5. Lancer le projet

### Prerequis

- Android Studio recent
- SDK Android installe
- un emulateur ou un appareil Android

### Configuration actuelle

- `minSdk = 24`
- `targetSdk = 36`

### Commandes utiles

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:compileDebugAndroidTestKotlin
./gradlew :app:lintDebug
./gradlew :app:assembleRelease
```

## 6. Architecture du projet

Le projet suit une architecture en couches :

```text
app/src/main/java/fr/vlegall/tbm
|
+-- data
|   +-- local
|   |   +-- FavoritesDataStore.kt
|   +-- remote
|   |   +-- api
|   |   |   +-- VeloApi.kt
|   |   +-- model
|   |   |   +-- ExploreRecordsResponseDto.kt
|   |   +-- network
|   |       +-- ApiClient.kt
|   +-- repository
|       +-- StationRepositoryImpl.kt
|       +-- FavoritesRepositoryImpl.kt
|       +-- LocationRepositoryImpl.kt
|
+-- domain
|   +-- model
|   |   +-- Station.kt
|   |   +-- UserLocation.kt
|   |   +-- DashboardStats.kt
|   +-- repository
|   |   +-- StationRepository.kt
|   |   +-- FavoritesRepository.kt
|   |   +-- LocationRepository.kt
|   +-- usecase
|       +-- GetStationsPageUseCase.kt
|       +-- GetStationsByDistancePageUseCase.kt
|       +-- GetAllStationsUseCase.kt
|       +-- GetDashboardStatsUseCase.kt
|       +-- GetStationDetailUseCase.kt
|       +-- FetchCurrentLocationUseCase.kt
|       +-- GetStationDistanceUseCase.kt
|       +-- ToggleFavoriteUseCase.kt
|       +-- SetFavoriteUseCase.kt
|       +-- ObserveFavoriteIdsUseCase.kt
|
+-- ui
|   +-- home
|   |   +-- HomeContract.kt
|   |   +-- HomeRoute.kt
|   |   +-- HomeScreen.kt
|   |   +-- HomeViewModel.kt
|   +-- detail
|   |   +-- DetailContract.kt
|   |   +-- DetailRoute.kt
|   |   +-- StationDetailScreen.kt
|   |   +-- DetailViewModel.kt
|   +-- map
|   |   +-- MapContract.kt
|   |   +-- MapRoute.kt
|   |   +-- MapScreen.kt
|   +-- navigation
|   |   +-- AppRoute.kt
|   |   +-- AppNavHost.kt
|   +-- components
|   |   +-- StationCard.kt
|   +-- common
|   |   +-- UiText.kt
|   +-- location
|       +-- LocationPermissionRequester.kt
|
+-- di
|   +-- AppContainer.kt
|
+-- MainActivity.kt
+-- TBMApplication.kt
```

### Role de chaque couche

#### `data`

La couche `data` sait comment recuperer ou persister les donnees.

Elle contient :

- l'acces reseau via Retrofit
- le mapping DTO -> modele domaine
- la persistance locale des favoris
- l'acces a la localisation
- les caches et la logique de pagination

Exemple :

- [StationRepositoryImpl.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/data/repository/StationRepositoryImpl.kt) gere les appels API, les caches de pages, les chargements complets et le detail station

#### `domain`

La couche `domain` exprime les regles applicatives.

Elle contient :

- les modeles metier
- les contrats de repository
- les use cases

Exemple :

- [GetDashboardStatsUseCase.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/domain/usecase/GetDashboardStatsUseCase.kt) calcule le dashboard a partir de la liste complete des stations

#### `ui`

La couche `ui` affiche l'etat et transforme les interactions utilisateur en evenements.

Elle contient :

- les ecrans Compose
- les routes
- les contrats d'etat `UiState` / `UiEvent`
- les `ViewModel`

Exemple :

- [HomeScreen.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/home/HomeScreen.kt) affiche la liste
- [HomeRoute.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/home/HomeRoute.kt) fait le branchement Compose <-> ViewModel

#### `di`

La couche `di` assemble les dependances du projet.

- [AppContainer.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/di/AppContainer.kt) fournit repositories et use cases

Ici, la DI est manuelle mais structuree. Pour un projet de taille TP, c'est un bon compromis entre clarte et simplicite.

## 7. MVVM dans ce projet

Le projet applique reelement le concept MVVM, et pas seulement un `ViewModel` colle a un ecran.

### M = Model

Dans ce projet, le `Model` ne se limite pas a une `data class`.

Il inclut :

- les modeles metier comme [Station.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/domain/model/Station.kt)
- les repositories du domaine
- les use cases
- la couche `data` qui sait comment recuperer les donnees

Autrement dit, le `Model` represente tout ce qui touche a la donnee et aux regles metier.

### V = View

La `View` est composee des ecrans Compose :

- [HomeScreen.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/home/HomeScreen.kt)
- [StationDetailScreen.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/detail/StationDetailScreen.kt)
- [MapScreen.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/map/MapScreen.kt)

Leur role est volontairement limite :

- afficher un etat
- emettre des evenements utilisateur
- ne pas contenir la logique metier
- ne pas appeler directement Retrofit
- ne pas manipuler directement DataStore

### VM = ViewModel

Les `ViewModel` portent l'etat et orchestrent les use cases :

- [HomeViewModel.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/home/HomeViewModel.kt)
- [DetailViewModel.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/detail/DetailViewModel.kt)

Ils :

- exposent des `StateFlow`
- recoivent des `UiEvent`
- appellent les use cases
- convertissent les resultats en `UiState`
- gerent les annulations, les erreurs, les chargements et les refresh

### Concretement

Le schema global est le suivant :

```text
Utilisateur
   |
   v
Composable Screen
   |
   v
UiEvent
   |
   v
ViewModel
   |
   v
UseCase
   |
   v
Repository
   |
   +--> API
   +--> DataStore
   +--> Location Services
   |
   v
Resultat domaine
   |
   v
UiState
   |
   v
Composable Screen
```

### Pourquoi cette approche est bonne

- la vue est simple a lire
- la logique metier est testable
- chaque responsabilite est a sa place
- l'application evolue plus facilement
- on peut faire varier l'implementation `data` sans casser l'UI

## 8. Flux de donnees

### Exemple 1 - Chargement de la liste

1. `HomeRoute` observe `HomeViewModel`.
2. `HomeViewModel` declenche `GetStationsPageUseCase`.
3. Le use case appelle `StationRepository`.
4. `StationRepositoryImpl` interroge l'API, gere les caches et renvoie des `Station`.
5. Le `ViewModel` transforme le resultat en `HomeUiState.Success`.
6. `HomeScreen` se recompose.

### Exemple 2 - Favori

1. L'utilisateur clique sur l'action favori.
2. `HomeScreen` emet `HomeUiEvent.ToggleFavorite`.
3. `HomeViewModel` appelle `ToggleFavoriteUseCase`.
4. `FavoritesRepositoryImpl` delegue a `FavoritesDataStore`.
5. Le flux `favoriteIds` emet une nouvelle valeur.
6. L'interface se met a jour automatiquement.

### Exemple 3 - Tri "Pres de moi"

1. L'utilisateur demande la localisation.
2. La permission est geree par [LocationPermissionRequester.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/location/LocationPermissionRequester.kt).
3. `HomeViewModel` appelle `FetchCurrentLocationUseCase`.
4. Le repository de localisation renvoie `UserLocation`.
5. Le `ViewModel` recharge les pages via `GetStationsByDistancePageUseCase`.
6. Le repository demande a l'API un `order_by distance(...)`.
7. La liste affiche les stations dans le bon ordre global, pas seulement dans l'ordre d'une page locale.

## 9. Differences avec les TP et pourquoi c'est mieux

Cette section est la plus importante si l'on veut comprendre le projet.

Les TP ont une logique pedagogique : aller vite, montrer un concept, concentrer le code dans peu de fichiers. C'est tres bien pour apprendre. En revanche, une application reelle doit aller plus loin sur la structure, la testabilite et la robustesse.

### 9.1 Par rapport au TP2

Le TP2 propose une recherche et un refresh directement dans le composable, avec etat local et logique reseau dans l'ecran.

Dans ce projet :

- la recherche est pilotee par `HomeViewModel`
- un `debounce` limite les appels inutiles
- le refresh ne vit pas dans la vue
- la pagination est geree proprement
- les etats de chargement / erreur / vide sont explicites

Pourquoi c'est mieux :

- le composable reste lisible
- la logique est testable
- on n'entasse pas reseau + UI + etat local dans une seule fonction
- l'application reste scalable si la liste grandit

### 9.2 Par rapport au TP3

Le TP3 introduit MVVM, mais sous une forme tres simplifiee : peu de fichiers, un `ViewModel` central, detail par index, logique encore tres proche de l'ecran.

Dans ce projet :

- on a une vraie separation `data / domain / ui`
- les contrats `UiState` / `UiEvent` sont explicites
- la navigation detail ne repose pas sur l'index d'une liste
- le detail utilise un identifiant station stable
- la logique detail est dans un `DetailViewModel` dedie
- la vue ne connait pas Retrofit ni DataStore

Pourquoi c'est mieux :

- un index de liste n'est pas un identifiant fiable
- si la liste change, l'index peut pointer vers la mauvaise station
- un `ViewModel` dedie au detail isole clairement les responsabilites
- les use cases rendent la logique plus modulaire

### 9.3 Par rapport au tri par distance du TP3

Dans un TP, la tentation est souvent de charger une liste puis de la trier localement.

Dans ce projet, le tri par distance est fait cote serveur via l'API Opendatasoft.

Pourquoi c'est mieux :

- le tri est global sur tout le dataset
- on garde la pagination
- on ne trie pas seulement les 10 ou 20 elements deja charges
- le comportement reste juste meme avec un grand volume de donnees

### 9.4 Par rapport au TP4

Le TP4 montre comment brancher `osmdroid` dans Compose, avec une approche volontairement directe.

Dans ce projet :

- `osmdroid` est initialise proprement dans [MainActivity.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/MainActivity.kt)
- le cache des tuiles est place en interne dans `cacheDir`
- on n'ajoute pas de permissions de stockage externe obsoletes
- la carte a sa propre route `MapRoute`
- la bottom navigation est integree a la navigation globale
- le clic marqueur navigue vers le detail avec un vrai identifiant

Pourquoi c'est mieux :

- Android moderne n'encourage plus les permissions de stockage externe pour ce besoin
- le cache interne est plus propre et plus sur
- la carte est integree dans l'architecture existante, pas ajoutee "a cote"

### 9.5 Par rapport a l'API des TP

Les TP historiques utilisent souvent `api/records/1.0/search`.

Dans ce projet :

- toute l'application utilise `api/explore/v2.1/catalog/datasets/ci_vcub_p/records`
- detail, liste, recherche et tri par distance passent par un seul endpoint logique

Pourquoi c'est mieux :

- une seule strategie de requetage
- moins de duplication
- API plus recente
- maintenance plus simple

### 9.6 Par rapport a la gestion des permissions et side effects

Dans un TP, il est courant d'avoir des effets Android directement dans l'ecran.

Dans ce projet :

- la permission de localisation est isolee dans un helper Compose reutilisable
- l'ouverture Maps externe est declenchee depuis la route detail, pas depuis la couche metier

Pourquoi c'est mieux :

- separation plus nette entre UI pure et effets de plateforme
- code plus reutilisable
- moins de logique Android dispersee dans les composants

### 9.7 Par rapport a la testabilite

Les TP se concentrent surtout sur la fonctionnalite visible.

Dans ce projet :

- des tests unitaires couvrent les use cases et le repository
- des tests Compose existent pour les ecrans principaux
- les contrats et les use cases rendent les tests simples a cibler

Pourquoi c'est mieux :

- les regressions sont detectees plus tot
- on peut faire evoluer le code sans casser silencieusement des comportements

## 10. Choix de qualite du code

### Separation des responsabilites

Chaque classe a un role clair :

- les ecrans affichent
- les routes branchent les donnees
- les `ViewModel` pilotent l'etat
- les use cases expriment l'intention metier
- les repositories savent ou trouver la donnee

### Gestion des etats UI

Les etats ne sont pas des booleens disperses. Ils sont modelises via des contrats :

- [HomeContract.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/home/HomeContract.kt)
- [DetailContract.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/detail/DetailContract.kt)
- [MapContract.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/main/java/fr/vlegall/tbm/ui/map/MapContract.kt)

Cela evite les incoherences du type "loading + success + erreur" en meme temps.

### Gestion propre des erreurs

- erreurs transformees en `UiText`
- messages centralises
- annulations de coroutines traitees correctement
- retry disponible sur les principaux ecrans

### Optimisation reseau

- pagination
- cache de pages
- cache de detail
- mutualisation des chargements complets en cours
- recherche et tri delegues a l'API

### Robustesse navigation

- routes explicites
- argument detail encode dans l'URL
- deep link `tbm://station/{stationId}`
- detail base sur identifiant station plutot que position dans la liste

### Android moderne

- `collectAsStateWithLifecycle`
- `SavedStateHandle`
- `StateFlow`
- permissions runtime
- resource strings centralisees
- build release minifie

## 11. Tests et verification

Tests presents :

- tests unitaires repository
- tests unitaires use cases
- tests unitaires `HomeViewModel`
- tests UI Compose de base

Fichiers notables :

- [StationRepositoryImplTest.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/test/java/fr/vlegall/tbm/data/repository/StationRepositoryImplTest.kt)
- [GetAllStationsUseCaseTest.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/test/java/fr/vlegall/tbm/domain/usecase/GetAllStationsUseCaseTest.kt)
- [GetDashboardStatsUseCaseTest.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/test/java/fr/vlegall/tbm/domain/usecase/GetDashboardStatsUseCaseTest.kt)
- [HomeViewModelTest.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/test/java/fr/vlegall/tbm/ui/home/HomeViewModelTest.kt)
- [HomeScreenTest.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/androidTest/java/fr/vlegall/tbm/ui/HomeScreenTest.kt)
- [StationDetailScreenTest.kt](/home/le-gall/Bureau/EFREI/Android/TBM/app/src/androidTest/java/fr/vlegall/tbm/ui/StationDetailScreenTest.kt)

Verification technique deja passee sur le projet :

- compilation debug
- tests unitaires
- compilation androidTest
- lint debug
- build release minifie

## 12. Limites volontaires

Le projet est tres propre pour un rendu de TP, mais il reste volontairement simple sur certains points :

- la DI est manuelle via `AppContainer` plutot que Hilt
- la carte reste basee sur `AndroidView` car `osmdroid` n'a pas de composable natif
- les evolutions de versions Gradle / AGP / Kotlin peuvent etre faites dans une passe dediee, mais ne sont pas forcees ici pour eviter une migration inutilement risquee

## Conclusion

Le projet respecte les objectifs fonctionnels des TP tout en allant plus loin sur la qualite de code.

Il ne s'agit pas d'un simple copieur de TP :

- la structure est plus solide
- le MVVM est reellement applique
- la couche data est plus propre
- la navigation est plus robuste
- la geolocalisation et la carte sont mieux integrees
- l'API utilisee est unifiee et moderne
- le projet est plus testable, plus evolutif et plus maintenable

En resume : les TP ont servi de base pedagogique, mais l'application finale est une version plus aboutie, plus defendable techniquement et plus proche d'un vrai projet Android.
