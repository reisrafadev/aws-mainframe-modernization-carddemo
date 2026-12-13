import { http, ScreenResponse } from './client';
import type {
  AccountDetails,
  AccountUpdateRequest,
  BalanceView,
  CardDetails,
  CardPage,
  ExecutionView,
  JobInfo,
  MenuOption,
  PaymentResult,
  ReportRequest,
  ReportSubmission,
  ReportSummary,
  SignonResponse,
  TransactionAddRequest,
  TransactionDetails,
  TransactionPage,
  UserPage,
  UserRequest,
  UserView,
} from './types';

const q = (params: Record<string, string | number | undefined>) => {
  const s = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== '') s.set(k, String(v));
  });
  const str = s.toString();
  return str ? `?${str}` : '';
};

/** One function per legacy program; see docs/TRACEABILITY.md. */
export const CardDemoApi = {
  // COSGN00C
  signon: (userId: string, password: string) => http.post<SignonResponse>('/auth/signon', { userId, password }),
  // COMEN01C / COADM01C
  mainMenu: () => http.get<MenuOption[]>('/menu/main'),
  selectMain: (option: string) => http.post<MenuOption>('/menu/main/select', { option }),
  adminMenu: () => http.get<MenuOption[]>('/menu/admin'),
  selectAdmin: (option: string) => http.post<MenuOption>('/menu/admin/select', { option }),
  // COACTVWC / COACTUPC
  account: (accountId: string) => http.get<ScreenResponse<AccountDetails>>(`/accounts/${accountId}`),
  validateAccount: (accountId: string, r: AccountUpdateRequest) =>
    http.post<ScreenResponse<null>>(`/accounts/${accountId}/validate`, r),
  updateAccount: (accountId: string, r: AccountUpdateRequest) =>
    http.put<ScreenResponse<AccountDetails>>(`/accounts/${accountId}`, r),
  // COCRDLIC / COCRDSLC / COCRDUPC
  cards: (accountId: string, cardNumber: string, page: number) =>
    http.get<CardPage>(`/cards${q({ accountId, cardNumber, page })}`),
  card: (cardNumber: string, accountId: string) =>
    http.get<ScreenResponse<CardDetails>>(`/cards/${cardNumber}${q({ accountId })}`),
  validateCard: (cardNumber: string, r: object) => http.post<ScreenResponse<null>>(`/cards/${cardNumber}/validate`, r),
  updateCard: (cardNumber: string, r: object) => http.put<ScreenResponse<CardDetails>>(`/cards/${cardNumber}`, r),
  // COTRN00C / COTRN01C / COTRN02C
  transactions: (startTransactionId: string, page: number) =>
    http.get<TransactionPage>(`/transactions${q({ startTransactionId, page })}`),
  transaction: (id: string) => http.get<TransactionDetails>(`/transactions/${id}`),
  addTransaction: (r: TransactionAddRequest) => http.post<ScreenResponse<TransactionDetails>>('/transactions', r),
  // COBIL00C
  balance: (accountId: string) => http.get<BalanceView>(`/bill-payments/${accountId}`),
  pay: (accountId: string, confirm: string) =>
    http.post<ScreenResponse<PaymentResult>>('/bill-payments', { accountId, confirm }),
  // CORPT00C
  submitReport: (r: ReportRequest) => http.post<ScreenResponse<ReportSubmission | null>>('/reports/transactions', r),
  reports: () => http.get<ReportSummary[]>('/reports'),
  // COUSR00C - COUSR03C
  users: (startUserId: string, page: number) => http.get<UserPage>(`/users${q({ startUserId, page })}`),
  user: (userId: string) => http.get<UserView>(`/users/${userId}`),
  addUser: (r: UserRequest) => http.post<ScreenResponse<UserView>>('/users', r),
  updateUser: (userId: string, r: UserRequest) => http.put<ScreenResponse<UserView>>(`/users/${userId}`, r),
  deleteUser: (userId: string) => http.del<ScreenResponse<UserView>>(`/users/${userId}`),
  // Batch (CB* programs)
  batchJobs: () => http.get<JobInfo[]>('/batch/jobs'),
  runJob: (name: string, params: Record<string, string>) =>
    http.post<{ executionId: number; jobName: string }>(`/batch/jobs/${name}`, params),
  executions: () => http.get<ExecutionView[]>('/batch/executions'),
};
