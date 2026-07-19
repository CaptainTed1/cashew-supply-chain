import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '@/lib/apiClient';
import type { CashewTypeRequest, CashewTypeResponse } from './types';

export const cashewTypeKeys = {
  all: ['cashew-types'] as const,
};

export function useCashewTypes() {
  return useQuery({
    queryKey: cashewTypeKeys.all,
    queryFn: () => api.get<CashewTypeResponse[]>('/cashew-types'),
  });
}

export function useCreateCashewType() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: CashewTypeRequest) => api.post<CashewTypeResponse>('/cashew-types', body),
    onSuccess: () => qc.invalidateQueries({ queryKey: cashewTypeKeys.all }),
  });
}

export function useUpdateCashewType() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: CashewTypeRequest }) =>
      api.put<CashewTypeResponse>(`/cashew-types/${id}`, body),
    onSuccess: () => qc.invalidateQueries({ queryKey: cashewTypeKeys.all }),
  });
}
