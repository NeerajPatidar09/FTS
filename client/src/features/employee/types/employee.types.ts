export interface CreateEmployeeRequest {
  employeeCode: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  departmentId: number;
  designationId: number;
  joiningDate: string | null;
}

export interface Employee {
  id: number;
  employeeCode: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  departmentName: string;
  designationName: string;
  joiningDate: string;
  status: string;
}


export interface DepartmentOption {
  id: number;
  departmentName: string;
  departmentCode: string;
}

export interface DesignationOption {
  id: number;
  designationName: string;
  designationCode: string;
}

export type EmployeeFormValues = CreateEmployeeRequest;
