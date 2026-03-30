import { NextResponse } from "next/server";
import axios from "axios";
import { env } from "@/core/env/env.mjs";

export async function POST(request: Request) {
  try {
    const body = await request.json();

    const response = await axios.post(`${env.BACKEND_API_URL}/api/v1/auth/login`, body, {
      headers: {
        "Content-Type": "application/json",
      },
    });

    const { accessToken, refreshToken, user } = response.data.data;

    const res = NextResponse.json(
      {
        data: {
          accessToken,
          user,
        },
        message: "Login successful",
        status: 200,
        timestamp: new Date().toISOString(),
      },
      { status: 200 }
    );

    res.cookies.set("refreshToken", refreshToken, {
      httpOnly: true,
      secure: env.NODE_ENV === "production",
      sameSite: "strict",
      path: "/",
      maxAge: 30 * 24 * 60 * 60, // 30 days
    });

    return res;
  } catch (error: unknown) {
    if (axios.isAxiosError(error)) {
      return NextResponse.json(
        error.response?.data || { message: "Internal Server Error" },
        { status: error.response?.status || 500 }
      );
    }
    return NextResponse.json({ message: "Internal Server Error" }, { status: 500 });
  }
}
