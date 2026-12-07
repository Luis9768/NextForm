"use client";

import React, { useState } from "react";
import { AlertCircle, ArrowRight, Eye, EyeOff, Lock, Mail } from "lucide-react";
import { NexformLogo } from "@/components/brand/NexformLogo";
import { useAuth } from "@/context/AuthContext";
import { extractErrorMessage } from "@/lib/api";

export default function LoginPage() {
  const { login } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setIsSubmitting(true);
    try {
      await login(email, password);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="h-[100dvh] w-full overflow-hidden bg-[#050506] text-zinc-100 p-0 sm:p-2.5 flex">
      <div className="h-full w-full rounded-none sm:rounded-2xl border-0 sm:border border-zinc-800/80 bg-[#0b0b0d] grid grid-cols-1 md:grid-cols-12 overflow-hidden">
        {/* ====================================================================
            LEFT COLUMN: LOCKED FULL-HEIGHT LOGIN FORM (INSTANT SSR FIRST PAINT)
           ==================================================================== */}
        <div className="h-full md:col-span-6 lg:col-span-5 flex flex-col justify-between px-6 py-4 sm:px-8 sm:py-6 border-b md:border-b-0 md:border-r border-zinc-800/80 overflow-hidden">
          {/* Top Brand Bar */}
          <div className="shrink-0">
            <NexformLogo size="sm" />
          </div>

          {/* Center Login Form */}
          <div className="w-full max-w-sm mx-auto space-y-5 my-auto">
            <div className="space-y-1">
              <h1 className="text-xl sm:text-2xl font-bold tracking-tight text-zinc-50">
                Entrar no NextForm
              </h1>
            </div>

            <form className="space-y-3.5" onSubmit={handleSubmit}>
              {error && (
                <div
                  role="alert"
                  className="p-2.5 rounded-lg bg-red-950/40 border border-red-900/70 flex items-start gap-2 text-red-200 text-xs"
                >
                  <AlertCircle className="h-4 w-4 shrink-0 mt-0.5 text-red-400" />
                  <span>{error}</span>
                </div>
              )}

              <div className="space-y-1">
                <label
                  htmlFor="login-email"
                  className="block text-xs font-medium text-zinc-300"
                >
                  E-mail corporativo
                </label>
                <div className="relative">
                  <Mail
                    aria-hidden="true"
                    className="h-4 w-4 text-zinc-500 absolute left-3.5 top-2.5"
                  />
                  <input
                    id="login-email"
                    name="email"
                    type="email"
                    autoComplete="username"
                    spellCheck={false}
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    className="w-full h-9 pl-10 pr-4 bg-[#121215] border border-zinc-800 rounded-lg text-xs text-zinc-100 placeholder-zinc-600 focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-zinc-400 transition-colors"
                    placeholder="voce@headsetbrasil.com"
                  />
                </div>
              </div>

              <div className="space-y-1">
                <label
                  htmlFor="login-password"
                  className="block text-xs font-medium text-zinc-300"
                >
                  Senha
                </label>
                <div className="relative">
                  <Lock
                    aria-hidden="true"
                    className="h-4 w-4 text-zinc-500 absolute left-3.5 top-2.5"
                  />
                  <input
                    id="login-password"
                    name="password"
                    type={showPassword ? "text" : "password"}
                    autoComplete="current-password"
                    required
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="w-full h-9 pl-10 pr-10 bg-[#121215] border border-zinc-800 rounded-lg text-xs text-zinc-100 placeholder-zinc-600 focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-zinc-400 transition-colors"
                    placeholder="••••••••"
                  />
                  <button
                    type="button"
                    tabIndex={-1}
                    aria-label={showPassword ? "Ocultar senha" : "Ver senha"}
                    onClick={() => setShowPassword((prev) => !prev)}
                    className="absolute right-3 top-2.5 text-zinc-500 hover:text-zinc-200 transition-colors"
                  >
                    {showPassword ? (
                      <EyeOff className="h-4 w-4" aria-hidden="true" />
                    ) : (
                      <Eye className="h-4 w-4" aria-hidden="true" />
                    )}
                  </button>
                </div>
              </div>

              <button
                type="submit"
                disabled={isSubmitting}
                className="w-full h-9 px-4 rounded-lg bg-zinc-100 hover:bg-zinc-200 active:scale-[0.98] disabled:opacity-50 text-zinc-950 font-semibold text-xs flex items-center justify-center gap-2 transition-colors"
              >
                <span>
                  {isSubmitting ? "Autenticando…" : "Entrar no NextForm"}
                </span>
                <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
              </button>
            </form>
          </div>

          {/* Footer Meta */}
          <div className="text-[11px] text-zinc-500 font-mono shrink-0">
            <span>NextForm</span>
          </div>
        </div>

        {/* ====================================================================
            RIGHT COLUMN: CLEAN VISUAL IMAGE OF PEOPLE, ORGANIZATION & TECH
           ==================================================================== */}
        <div className="hidden md:flex h-full md:col-span-6 lg:col-span-7 relative bg-[#070709] overflow-hidden flex-col justify-end">
          <img
            src="https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=1080&q=70&fm=webp"
            alt="Equipe em ambiente tecnológico de gestão de pessoas e processos"
            width={1080}
            height={720}
            decoding="async"
            fetchPriority="high"
            className="absolute inset-0 w-full h-full object-cover object-center grayscale contrast-110 brightness-[0.6] select-none pointer-events-none"
          />

          <div
            className="absolute inset-0 pointer-events-none"
            style={{
              background:
                "linear-gradient(180deg, rgba(7,7,9,0.2) 0%, rgba(7,7,9,0.35) 55%, rgba(7,7,9,0.92) 100%)",
            }}
          />

          <div className="relative z-10 p-8 lg:p-10 space-y-2.5 max-w-2xl">
            <h2 className="text-2xl lg:text-3xl font-bold tracking-tight text-white leading-tight text-balance">
              Tecnologia e organização conectadas ao desenvolvimento de pessoas.
            </h2>
            <p className="text-xs sm:text-sm text-zinc-300 leading-relaxed max-w-xl">
              Estrutura clara para acompanhar processos, orientar equipes com
              transparência e evoluir a qualidade de cada atendimento.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
