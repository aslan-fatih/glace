# Implementation Roadmap

## ✅ Phase 1: Project Skeleton — COMPLETED
- [x] Spring Boot 3.5.13 with Web, Security, WebFlux, Cache, Validation, Actuator, JWT, SpringDoc
- [x] React 19 + Vite + TypeScript + Tailwind CSS
- [x] Docker Compose (backend + frontend + Redis)
- [x] Multi-stage Dockerfiles for both services
- [x] Nginx config with SPA fallback + API proxy

## ✅ Phase 2: Authentication Layer — COMPLETED
- [x] `XtreamApiClient` — WebClient-based Xtream player_api.php calls
- [x] `JwtService` — generateToken / extractCredentials / isTokenValid (JJWT 0.12.x)
- [x] `JwtAuthFilter` — OncePerRequestFilter, stateless auth
- [x] `SecurityConfig` — CSRF disabled, CORS configured, stateless sessions
- [x] `POST /api/v1/auth/login` — validates against Xtream, returns JWT
- [x] Frontend `authStore` (Zustand + persist), `LoginPage`, axios interceptors

## ✅ Phase 3: Content Discovery — COMPLETED
- [x] `XtreamProxyService` — live/vod/series categories, streams, search
- [x] `LiveTvController`, `VodController`, `SeriesController`, `SearchController`
- [x] Sidebar with Framer Motion `layoutId` active indicator
- [x] Category pill filters, responsive grid layouts
- [x] `ChannelCard`, `MovieCard`, `SeriesCard` with hover animations
- [x] `SearchPage` with debounced query, grouped results
- [x] TanStack Query v5 hooks with staleTime caching

## ✅ Phase 4: Video Integration — COMPLETED
- [x] `StreamController` — `/api/v1/stream/{type}/{id}` proxy endpoint
- [x] `VideoPlayer` — Video.js + HLS.js with reactive stream source
- [x] `PlayerModal` — Cinema mode, ESC to close, Framer Motion transitions
- [x] `recentlyWatchedStore` — Zustand persist, last 20 items
- [x] `playerStore` — global player state

## ✅ Phase 5: Optimization — COMPLETED
- [x] `CacheConfig` — Caffeine (dev) with 30 min TTL for categories
- [x] `application-prod.properties` — Redis cache for production
- [x] `@Cacheable` on live/vod/series category endpoints
- [x] `PageTransition` component — Framer Motion page-level fade/slide
- [x] `Skeleton` / `CardSkeleton` / `ChannelSkeleton` loading states
- [x] Global glassmorphism CSS tokens in Tailwind config

## ✅ Phase 6: Series Detail & Home Dashboard — COMPLETED
- [x] `HomePage` — Welcome screen with recently watched grid + quick nav shortcuts
- [x] `SeriesDetailPage` — `/series/:id` route with cover, meta, season selector, episode list
- [x] `SeriesCard` updated — navigates to `/series/:id` instead of playing directly
- [x] `Sidebar` updated — Home nav item added
- [x] `App.tsx` — `/home`, `/series/:id` routes registered; default redirect → `/home`

## ✅ Phase 7: Movie Detail Modal & EPG Panel — COMPLETED
- [x] `MovieDetailModal` — Full-screen modal with backdrop poster, rating, genre, plot, cast, director + Play button
- [x] `MovieCard` — `onClick` prop override (opens modal instead of playing directly)
- [x] `MoviesPage` & `SearchPage` — wired to `MovieDetailModal`
- [x] `ChannelCard` — EPG button (calendar icon) + `isSelected` highlight state
- [x] `LiveTVPage` — `EpgPanel` slide-in sidebar showing up to 6 programme entries with live indicator

## ✅ Phase 8: Production Readiness — COMPLETED
- [x] `docker-compose.yml` — backend + frontend + Redis with health checks and dependency ordering
- [x] `.env.example` — JWT_SECRET, JWT_EXPIRATION, CORS_ALLOWED_ORIGINS documented
- [x] `README.md` — quick start, dev setup, tech stack table, feature list
- [x] `ErrorBoundary` component — catches React runtime errors, shows friendly reload screen
- [x] `main.tsx` — app wrapped in `<ErrorBoundary>`
- [x] `LoginPage` — post-login redirect fixed to `/home`

## ✅ Phase 9: Favorites & Pagination — COMPLETED
- [x] `favoritesStore` — Zustand persist store for movies, series, channels (toggle + isFavorite selectors)
- [x] `MovieCard` — heart button overlay (top-right), always visible when favorited, hover-revealed otherwise
- [x] `SeriesCard` — heart button overlay with same UX pattern
- [x] `ChannelCard` — inline heart button always visible next to EPG button
- [x] `FavoritesPage` — tabbed view (Channels / Movies / Series) with counts, empty states, MovieDetailModal wired
- [x] `/favorites` route registered in `App.tsx`; Favorites nav item added to `Sidebar`
- [x] `MoviesPage` — client-side pagination: 48 items initially, "Load more (N remaining)" button
- [x] `SeriesPage` — client-side pagination: 48 items initially, "Load more (N remaining)" button
- [x] `LiveTVPage` — client-side pagination: 96 channels initially, "Load more (N remaining)" button; category switch resets count

