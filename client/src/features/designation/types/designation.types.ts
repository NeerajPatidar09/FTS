export interface Designation {
  id: number;
  designationCode: string;
  designationName: string;
  active: boolean;
}

export interface DesignationRequest {
  designationCode: string;
  designationName: string;
}

export type DesignationListResponse = Designation[];
