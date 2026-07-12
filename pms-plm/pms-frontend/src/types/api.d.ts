export interface Result<T = any> {
  code: number
  data: T
  message: string
}

export interface PageResult<T = any> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface PageParams {
  page: number
  size: number
  [key: string]: any
}
