import { QueryClient, QueryCache } from '@tanstack/react-query';
import { getErrorMessage } from '@/types/api';
import { toast } from '@/components/toast/toastStore';

/**
 * Shared QueryClient. Queries surface failures as a global error toast (per the plan); mutations are
 * left to their callers so forms can map field-level validation errors inline.
 */
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      retry: 1,
      refetchOnWindowFocus: false,
    },
    mutations: {
      retry: 0,
    },
  },
  queryCache: new QueryCache({
    onError: (error) => {
      toast.error(getErrorMessage(error));
    },
  }),
});
