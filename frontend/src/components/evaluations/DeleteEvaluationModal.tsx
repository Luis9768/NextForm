"use client";

import React, { useEffect, useState } from "react";
import { createPortal } from "react-dom";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { AnimatePresence, motion } from "framer-motion";
import { callsApi, evaluationsApi, extractErrorMessage } from "@/lib/api";

export interface DeleteEvaluationTarget {
  kind: "evaluation" | "call";
  id: string;
  code?: string;
  analystName?: string;
  sector?: string;
  isPendingCall?: boolean;
}

interface DeleteEvaluationModalProps {
  target: DeleteEvaluationTarget | null;
  onClose: () => void;
  onDeleted?: () => void;
}

const PRESET_REASONS = [
  "Avaliação errada",
  "Analista ou formulário incorreto",
  "Áudio trocado ou corrompido",
  "Registro duplicado",
  "Teste de sistema",
];

export function DeleteEvaluationModal({
  target,
  onClose,
  onDeleted,
}: DeleteEvaluationModalProps) {
  const queryClient = useQueryClient();
  const [mounted, setMounted] = useState(false);
  const [reason, setReason] = useState("");
  const [deleteError, setDeleteError] = useState<string | null>(null);

  useEffect(() => {
    setMounted(true);
  }, []);

  useEffect(() => {
    if (target) {
      setReason("");
      setDeleteError(null);
    }
  }, [target]);

  const deleteMutation = useMutation({
    mutationFn: async () => {
      if (!target) throw new Error("Nenhum registro selecionado para exclusão.");
      const cleanReason = reason.trim();
      if (cleanReason.length < 3) {
        throw new Error("Informe o motivo da exclusão (ex: Avaliação errada).");
      }
      if (target.kind === "evaluation") {
        await evaluationsApi.delete(target.id, cleanReason);
      } else {
        await callsApi.delete(target.id, cleanReason);
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["evaluations-list"] });
      queryClient.invalidateQueries({ queryKey: ["calls-list"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard-summary"] });
      if (target) {
        queryClient.invalidateQueries({
          queryKey: ["evaluation-detail", target.id],
        });
        queryClient.invalidateQueries({
          queryKey: ["call-detail", target.id],
        });
      }
      onDeleted?.();
      onClose();
    },
    onError: (err) => {
      setDeleteError(extractErrorMessage(err));
    },
  });

  if (!target || !mounted) return null;

  const isPending = Boolean(target.isPendingCall || target.kind === "call");
  const cleanReason = reason.trim();
  const canConfirm = cleanReason.length >= 3 && !deleteMutation.isPending;

  return createPortal(
    <AnimatePresence>
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        transition={{ duration: 0.16 }}
        className="theme-surface fixed inset-0 z-[110] bg-black/70 backdrop-blur-[2px] flex items-center justify-center p-4"
        onClick={onClose}
      >
        <motion.div
          initial={{ opacity: 0, y: 10, scale: 0.99 }}
          animate={{ opacity: 1, y: 0, scale: 1 }}
          exit={{ opacity: 0, y: 8, scale: 0.99 }}
          transition={{ duration: 0.18, ease: [0.16, 1, 0.3, 1] }}
          onClick={(e) => e.stopPropagation()}
          role="dialog"
          aria-modal="true"
          aria-labelledby="delete-evaluation-title"
          className="w-full max-w-lg rounded-xl border border-zinc-800 bg-[#0b0b0d] text-zinc-100 overflow-hidden"
        >
          {/* Cabeçalho Editorial Minimalista */}
          <div className="px-6 py-5 border-b border-zinc-800/80 bg-[#09090b] flex items-start justify-between gap-4">
            <div className="space-y-1.5 min-w-0">
              <div className="flex items-center gap-2">
                <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-[10px] font-mono uppercase tracking-[0.05em] bg-[#FDEBEC] text-[#9F2F2D] dark:bg-red-950/60 dark:text-red-300 border border-red-900/30">
                  {isPending ? "Exclusão • Fila Pendente" : "Exclusão • Avaliação"}
                </span>
                {target.code && (
                  <span className="font-mono text-xs text-zinc-400">
                    #{target.code.replace(/^#/, "")}
                  </span>
                )}
              </div>
              <h2
                id="delete-evaluation-title"
                className="text-base font-bold text-zinc-100 tracking-tight"
              >
                {isPending
                  ? "Confirmar exclusão de avaliação pendente"
                  : "Confirmar exclusão de avaliação"}
              </h2>
              <p className="text-xs text-zinc-400 leading-relaxed">
                Esta ação remove permanentemente o registro e a gravação
                vinculada do sistema.
              </p>
            </div>

            <button
              type="button"
              onClick={onClose}
              aria-label="Fechar confirmação"
              className="h-8 w-8 rounded-lg border border-zinc-800 bg-[#121215] hover:bg-zinc-800 text-zinc-400 hover:text-zinc-100 flex items-center justify-center shrink-0 transition-colors"
            >
              <svg
                width="14"
                height="14"
                viewBox="0 0 16 16"
                fill="none"
                aria-hidden="true"
              >
                <path
                  d="M3.5 3.5L12.5 12.5M12.5 3.5L3.5 12.5"
                  stroke="currentColor"
                  strokeWidth="1.75"
                  strokeLinecap="round"
                />
              </svg>
            </button>
          </div>

          {/* Corpo do Modal */}
          <div className="p-6 space-y-5">
            {/* Resumo do Registro Selecionado */}
            {(target.analystName || target.code || target.sector) && (
              <div className="p-3.5 rounded-lg border border-zinc-800/90 bg-[#121215] flex items-center justify-between gap-3">
                <div className="min-w-0">
                  <span className="text-[10px] font-mono uppercase tracking-wider text-zinc-500 block">
                    Analista / Registro
                  </span>
                  <p className="text-xs font-semibold text-zinc-100 truncate mt-0.5">
                    {target.analystName || "Registro Selecionado"}
                  </p>
                </div>
                <div className="flex items-center gap-2 shrink-0">
                  {target.sector && (
                    <span className="px-2 py-0.5 rounded border border-zinc-800 bg-[#0b0b0d] text-[10px] font-mono text-zinc-300">
                      {target.sector}
                    </span>
                  )}
                  {target.code && (
                    <span className="px-2 py-0.5 rounded border border-zinc-800 bg-[#0b0b0d] text-[11px] font-mono font-semibold text-zinc-200">
                      #{target.code.replace(/^#/, "")}
                    </span>
                  )}
                </div>
              </div>
            )}

            {/* Seleção Rápida + Campo de Motivo Obrigatório */}
            <div className="space-y-2.5">
              <div className="flex items-center justify-between">
                <label
                  htmlFor="delete-evaluation-reason"
                  className="text-xs font-semibold text-zinc-200"
                >
                  Motivo da exclusão *
                </label>
                <span className="text-[10px] font-mono text-zinc-500">
                  Obrigatório para auditoria
                </span>
              </div>

              <div className="flex flex-wrap gap-1.5">
                {PRESET_REASONS.map((preset) => {
                  const selected =
                    reason.trim().toLowerCase() === preset.toLowerCase();
                  return (
                    <button
                      key={preset}
                      type="button"
                      onClick={() => {
                        setReason(preset);
                        setDeleteError(null);
                      }}
                      className={`px-2.5 py-1 rounded-md border text-[11px] font-mono transition-colors ${
                        selected
                          ? "border-zinc-300 bg-zinc-100 text-zinc-950 font-semibold"
                          : "border-zinc-800 bg-[#121215] text-zinc-300 hover:border-zinc-600 hover:text-zinc-100"
                      }`}
                    >
                      {preset}
                    </button>
                  );
                })}
              </div>

              <input
                id="delete-evaluation-reason"
                type="text"
                autoFocus
                value={reason}
                onChange={(e) => {
                  setReason(e.target.value);
                  if (deleteError) setDeleteError(null);
                }}
                onKeyDown={(e) => {
                  if (e.key === "Enter" && canConfirm) {
                    e.preventDefault();
                    deleteMutation.mutate();
                  }
                }}
                placeholder="Ex: Avaliação errada, analista trocado ou registro duplicado..."
                className="w-full h-10 px-3.5 rounded-lg border border-zinc-800 bg-[#121215] text-xs text-zinc-100 placeholder:text-zinc-500 focus:outline-none focus:border-zinc-500"
              />
            </div>

            {deleteError && (
              <div className="p-3 rounded-lg border border-red-900/70 bg-red-950/30 text-xs text-red-200">
                {deleteError}
              </div>
            )}
          </div>

          {/* Rodapé de Confirmação */}
          <div className="px-6 py-4 border-t border-zinc-800/80 bg-[#09090b] flex items-center justify-end gap-2.5">
            <button
              type="button"
              onClick={onClose}
              disabled={deleteMutation.isPending}
              className="h-9 px-4 rounded-md border border-zinc-800 bg-[#121215] hover:bg-zinc-800 text-xs font-medium text-zinc-300 transition-colors"
            >
              Cancelar
            </button>

            <button
              type="button"
              disabled={!canConfirm}
              onClick={() => deleteMutation.mutate()}
              className="h-9 px-4 rounded-md bg-[#9F2F2D] hover:bg-[#862624] text-white text-xs font-semibold inline-flex items-center gap-2 transition-all active:scale-[0.98] disabled:opacity-40 disabled:pointer-events-none"
            >
              <svg
                width="13"
                height="13"
                viewBox="0 0 16 16"
                fill="none"
                aria-hidden="true"
              >
                <path
                  d="M2.5 4H13.5M5.5 4V2.75C5.5 2.33579 5.83579 2 6.25 2H9.75C10.1642 2 10.5 2.33579 10.5 2.75V4M6.5 7.25V11.25M9.5 7.25V11.25M3.75 4L4.35 12.8C4.38 13.47 4.93 14 5.6 14H10.4C11.07 14 11.62 13.47 11.65 12.8L12.25 4"
                  stroke="currentColor"
                  strokeWidth="1.5"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                />
              </svg>
              <span>
                {deleteMutation.isPending
                  ? "Excluindo..."
                  : "Confirmar Exclusão"}
              </span>
            </button>
          </div>
        </motion.div>
      </motion.div>
    </AnimatePresence>,
    document.body
  );
}
