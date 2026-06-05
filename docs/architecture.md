# Architecture & Data Flow

## 1. Proxy Authentication Flow
The frontend must NEVER store the Xtream URL/Credentials directly in cleartext.
1. Frontend sends `host`, `username`, `password` to `/api/v1/auth/login`.
2. Backend validates these against the Xtream `player_api.php`.
3. Backend generates a JWT containing the Xtream credentials in an encrypted claim.
4. Frontend stores JWT in `HttpOnly` cookie or Secure LocalStorage.

## 2. API Proxying (Backend Responsibilities)
- **Endpoint Transformation:** Convert Xtream's PHP-style JSON response into clean, camelCase DTOs.
- **EPG Optimization:** Xtream EPG data is heavy. Backend must parse XMLTV/JSON and provide paginated fragments.
- **Stream URL Masking:** Backend provides a proxy URL for streams to prevent CORS issues and hide the source provider.

## 3. UI/UX - The "Apple-Like" Design System
- **Background:** Dark mode first (#000000). Use high-intensity background blur (20px-40px).
- **Cards:** Border radius: 18px - 24px. Subtle 1px white border with 10% opacity.
- **Sidebar:** Fixed left, 280px width, semi-transparent glassmorphism.
- **Interaction:** Every click/navigation must have a 0.2s ease-in-out transition.