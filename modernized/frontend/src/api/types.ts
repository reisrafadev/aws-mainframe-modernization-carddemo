export interface SignonResponse {
  token: string;
  expiresIn: number;
  userId: string;
  userType: 'A' | 'U';
  firstName: string;
  lastName: string;
  nextTransaction: string;
  nextProgram: string;
}

export interface MenuOption {
  number: number;
  name: string;
  program: string;
  transactionId: string;
  userType: string;
  installed: boolean;
}

export interface DateParts { year: string; month: string; day: string }
export interface PhoneParts { areaCode: string; prefix: string; lineNumber: string }
export interface SsnParts { part1: string; part2: string; part3: string }

export interface CustomerView {
  customerId: number;
  firstName: string;
  middleName?: string;
  lastName: string;
  addressLine1?: string;
  addressLine2?: string;
  city?: string;
  state?: string;
  zip?: string;
  country?: string;
  phone1?: PhoneParts;
  phone2?: PhoneParts;
  phone1Formatted?: string;
  phone2Formatted?: string;
  ssn?: SsnParts;
  ssnFormatted?: string;
  governmentId?: string;
  dateOfBirth?: string;
  dateOfBirthParts?: DateParts;
  ficoScore?: number;
  eftAccountId?: string;
  primaryCardHolder?: string;
  version: number;
}

export interface AccountDetails {
  accountId: number;
  activeStatus: string;
  openDate?: string;
  openDateParts?: DateParts;
  expirationDate?: string;
  expirationDateParts?: DateParts;
  reissueDate?: string;
  reissueDateParts?: DateParts;
  creditLimit: number;
  cashCreditLimit: number;
  currentBalance: number;
  currentCycleCredit: number;
  currentCycleDebit: number;
  groupId?: string;
  cardNumber?: string;
  version: number;
  customer: CustomerView;
}

export interface AccountUpdateRequest {
  activeStatus: string;
  openDate: DateParts;
  expirationDate: DateParts;
  reissueDate: DateParts;
  creditLimit: string;
  cashCreditLimit: string;
  currentBalance: string;
  currentCycleCredit: string;
  currentCycleDebit: string;
  groupId: string;
  ssn: SsnParts;
  dateOfBirth: DateParts;
  ficoScore: string;
  firstName: string;
  middleName: string;
  lastName: string;
  addressLine1: string;
  addressLine2: string;
  city: string;
  state: string;
  zip: string;
  country: string;
  phone1: PhoneParts;
  phone2: PhoneParts;
  governmentId: string;
  eftAccountId: string;
  primaryCardHolder: string;
  accountVersion: number;
  customerVersion: number;
}

export interface CardRow { accountId: number; cardNumber: string; activeStatus: string }
export interface CardPage {
  cards: CardRow[];
  page: number;
  hasNextPage: boolean;
  hasPreviousPage: boolean;
  message?: string;
}
export interface CardDetails {
  accountId: number;
  cardNumber: string;
  embossedName: string;
  activeStatus: string;
  expiryMonth: string;
  expiryYear: string;
  expiryDay: string;
  version: number;
}

export interface TransactionRow {
  transactionId: string;
  date: string;
  description: string;
  amount: number;
  amountFormatted: string;
}
export interface TransactionPage {
  transactions: TransactionRow[];
  page: number;
  hasNextPage: boolean;
  hasPreviousPage: boolean;
}
export interface TransactionDetails {
  transactionId: string;
  cardNumber: string;
  typeCode: string;
  categoryCode: string;
  source: string;
  description: string;
  amount: number;
  amountFormatted: string;
  origDate: string;
  procDate: string;
  merchantId: string;
  merchantName: string;
  merchantCity: string;
  merchantZip: string;
}
export interface TransactionAddRequest {
  accountId: string;
  cardNumber: string;
  typeCode: string;
  categoryCode: string;
  source: string;
  description: string;
  amount: string;
  origDate: string;
  procDate: string;
  merchantId: string;
  merchantName: string;
  merchantCity: string;
  merchantZip: string;
  confirm: string;
}

export interface BalanceView { accountId: number; currentBalance: number; currentBalanceFormatted: string }
export interface PaymentResult { accountId: number; transactionId: string; amount: number; newBalance: number }

export interface ReportRequest {
  reportType: 'monthly' | 'yearly' | 'custom' | '';
  startMonth?: string;
  startDay?: string;
  startYear?: string;
  endMonth?: string;
  endDay?: string;
  endYear?: string;
  confirm: string;
}
export interface ReportSubmission { reportName: string; startDate: string; endDate: string; jobExecutionId: number }
export interface ReportSummary {
  reportId: number;
  jobName: string;
  reportName: string;
  fileName: string;
  contentType: string;
  jobExecutionId?: number;
  requestedBy?: string;
  createdAt: string;
}

export interface UserView { userId: string; firstName: string; lastName: string; userType: 'A' | 'U' }
export interface UserPage { users: UserView[]; page: number; hasNextPage: boolean; hasPreviousPage: boolean }
export interface UserRequest { userId?: string; firstName: string; lastName: string; password: string; userType: string }

export interface JobInfo { name: string; legacyPrograms: string; description: string }
export interface ExecutionView {
  executionId: number;
  jobName: string;
  status: string;
  exitCode: string;
  startTime?: string;
  endTime?: string;
  parameters: Record<string, string>;
}
