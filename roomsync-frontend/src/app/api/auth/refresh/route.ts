import { NextResponse } from "next/server";
import type { NextRequest } from "next/server";
import axios from "axios";
import { env } from "@/core/env/env.mjs";

export async function POST(request: NextRequest) {
  try {
    const refreshTokenCookie = request.cookies.get("refreshToken");

    if (!refreshTokenCookie) {
      return NextResponse.json({ message: "No refresh token provided" }, { status: 401 });
    }

    const refreshToken = refreshTokenCookie.value;

    const response = await axios.post(`${env.BACKEND_API_URL}/api/v1/auth/refresh`, {
      refreshToken,
    });

    const { accessToken, refreshToken: newRefreshToken } = response.data.data;

    const res = NextResponse.json(
      {
        data: {
          accessToken,
        },
        message: "Token refreshed successfully",
        status: 200,
        timestamp: new Date().toISOString(),
      },
      { status: 200 }
    );

    res.cookies.set("refreshToken", newRefreshToken, {
      httpOnly: true,
      secure: env.NODE_ENV === "production",
      sameSite: "strict",
      path: "/",
      maxAge: 30 * 24 * 60 * 60,
    });

    return res;
  } catch (error: unknown) {
    if (axios.isAxiosError(error)) {
      return NextResponse.json(
        error.response?.data || { message: "Internal Server Error" },
        { status: error.response?.status || 401 }
      );
    }
    return NextResponse.json({ message: "Internal Server Error" }, { status: 401 });
  }
}
