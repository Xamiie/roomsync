import { NextResponse } from "next/server";
import type { NextRequest } from "next/server";

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;

  const protectedPaths = ["/dashboard", "/admin", "/messages"];

  const isProtectedPath = protectedPaths.some((path) =>
    pathname.startsWith(path)
  );

  if (isProtectedPath) {
    const refreshToken = request.cookies.get("refreshToken");

    if (!refreshToken) {
      const url = new URL("/login", request.url);
      url.searchParams.set("callbackUrl", encodeURI(request.url));
      return NextResponse.redirect(url);
    }
  }

  if (pathname.startsWith("/admin")) {
    // In a real scenario, you might want to decode the JWT here or
    // fetch user roles from a lightweight edge-compatible store
    // to enforce ADMIN role at the edge.
    // For now, we rely on the backend for strict authorization
    // and let the client-side handle UI updates.
  }

  return NextResponse.next();
}

export const config = {
  matcher: ["/((?!api|_next/static|_next/image|favicon.ico).*)"],
};
