# Payroll API Guide for Frontend

Base path: `/api/v1/payrolls`

## 1) Data model

### PayrollRequest
Used by `POST /api/v1/payrolls` and `PUT /api/v1/payrolls/{id}`.

```json
{
  "employeeId": "uuid",
  "month": 7,
  "year": 2026
}
```

Fields:
- `employeeId` - required UUID of the employee
- `month` - required, `1..12`
- `year` - required, `>= 2000`

Note:
- `paymentStatus` is not sent from FE anymore.
- Payroll is created in `Processing` state by backend.
- Status is changed only through the dedicated status endpoint.

### PayrollResponse
Returned by CRUD endpoints.

Main fields:
- `id`
- `employeeId`
- `employeeName`
- `employeeEmail`
- `salaryLevelName`
- `month`
- `year`
- `totalApprovedHours`
- `hourlyRateAtTime`
- `baseSalaryAtTime`
- `grossSalary`
- `totalFines`
- `netSalary`
- `paymentStatus`
- `paidAt`
- `createdAt`
- `updatedAt`

### PagedResponse
Used by list endpoint.

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "last": true
}
```

## 2) Endpoints

### Get all payrolls
`GET /api/v1/payrolls`

Query params:
- `page` default `0`
- `size` default `10`
- `sortBy` default `createdAt`
- `sortDir` default `desc`
- `month` optional
- `year` optional

Examples:
- `/api/v1/payrolls`
- `/api/v1/payrolls?page=0&size=20`
- `/api/v1/payrolls?month=7&year=2026`

Response:
```json
{
  "code": 200,
  "message": "Lay danh sach payroll thanh cong!",
  "result": {
    "content": [
      {
        "id": "uuid",
        "employeeId": "uuid",
        "employeeName": "Nguyen Van A",
        "employeeEmail": "a@example.com",
        "salaryLevelName": "L2",
        "month": 7,
        "year": 2026,
        "totalApprovedHours": 160.0,
        "hourlyRateAtTime": 50000.0,
        "baseSalaryAtTime": 3000000.0,
        "grossSalary": 11000000.0,
        "totalFines": 200000.0,
        "netSalary": 10800000.0,
        "paymentStatus": "Processing",
        "paidAt": null,
        "createdAt": "2026-07-10T10:00:00",
        "updatedAt": "2026-07-10T10:00:00"
      }
    ],
    "page": 0,
    "size": 10,
    "totalElements": 1,
    "totalPages": 1,
    "last": true
  }
}
```

### Get payroll by id
`GET /api/v1/payrolls/{id}`

### Create payroll
`POST /api/v1/payrolls`

Body:
```json
{
  "employeeId": "uuid",
  "month": 7,
  "year": 2026
}
```

Behavior:
- Backend calculates:
  - `grossSalary = baseSalaryAtTime + hourlyRateAtTime * totalApprovedHours`
  - `netSalary = grossSalary - totalFines`
- `totalFines` is collected from unpaid fines in the same month/year.
- Payroll is created with `paymentStatus = Processing`.

### Update payroll snapshot
`PUT /api/v1/payrolls/{id}`

Body same as `PayrollRequest`.

Behavior:
- Recalculates payroll snapshot
- Does not change status to `Paid`
- If payroll is already `Paid`, backend may reject update depending on current service logic

### Change payroll status
`PATCH /api/v1/payrolls/{id}/status?status=Paid`

Query param:
- `status` - enum `PayrollStatus`
  - `Processing`
  - `Paid`
  - `Unpaid` if backend enum supports it, but current flow should mainly use `Processing` and `Paid`

Behavior:
- When status becomes `Paid`:
  - backend sets `paidAt`
  - backend updates matched `Fine` records from `UNPAID` to `PAID`
  - backend writes `paidAt` to those fines

### Delete payroll
`DELETE /api/v1/payrolls/{id}`

Behavior:
- Soft delete via `isDeleted = true`

## 3) Frontend integration notes

- Do not send `paymentStatus` in create/update payloads.
- Use the status endpoint only when payroll is approved and ready to be paid.
- For list screen, use pagination from `PagedResponse`.
- For month/year filters, pass both together.
- For display, show:
  - gross salary
  - total fines
  - net salary
  - payment status
  - paid at

## 4) Suggested FE flow

1. Open payroll list page.
2. Call `GET /api/v1/payrolls?page=0&size=10`.
3. Filter by month/year if needed.
4. Create payroll snapshot with `POST`.
5. Review details from `GET /{id}`.
6. When approved, call `PATCH /{id}/status?status=Paid`.
7. Refresh list/details after status change.

