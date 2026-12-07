import { NextRequest, NextResponse } from "next/server";

export function middleware(request: NextRequest) {
  if (request.nextUrl.pathname === "/") {
    const hasSession = request.cookies.get("nextform_session")?.value === "1";
    const destination = hasSession ? "/dashboard" : "/login";
    return NextResponse.redirect(new URL(destination, request.url));
  }
  return NextResponse.next();
}

export const config = {
  matcher: ["/"],
};
