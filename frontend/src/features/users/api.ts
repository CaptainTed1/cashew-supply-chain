import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '@/lib/apiClient';
import type { UserResponse } from '@/features/auth/types';
import type { UpdateUserRequest } from './types';

export const userKeys = {
  me: ['users', 'me'] as const,
  all: ['users', 'all'] as const,
};

export function useProfile() {
  return useQuery({
    queryKey: userKeys.me,
    queryFn: () => api.get<UserResponse>('/users/me'),
  });
}

export function useUpdateProfile() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: UpdateUserRequest) => api.put<UserResponse>('/users/me', body),
    onSuccess: (data) => qc.setQueryData(userKeys.me, data),
  });
}

export function useAllUsers() {
  return useQuery({
    queryKey: userKeys.all,
    queryFn: () => api.get<UserResponse[]>('/users/admin/all'),
  });
}

export function useDeleteUser() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => api.delete(`/users/admin/${id}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: userKeys.all }),
  });
}
