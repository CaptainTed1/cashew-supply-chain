/** Types mirroring the backend customer-order DTOs. */

export type OrderStatus = 'ORDERED' | 'IN_TRANSIT' | 'DELIVERED' | 'CANCELLED';

/** Mirrors `com.cashew.order.OrderItemResponse`. */
export interface OrderItemResponse {
  id: number;
  cashewTypeId: number;
  cashewName: string;
  quantityKg: number;
  pricePerKg: number | null;
  totalAmount: number | null;
}

/** Mirrors `com.cashew.order.CustomerOrderResponse`. */
export interface CustomerOrderResponse {
  id: number;
  customerId: number;
  customerName: string;
  orderDate: string;
  status: string;
  notes: string | null;
  totalAmount: number | null;
  items: OrderItemResponse[];
}

/** Mirrors `com.cashew.order.OrderItemRequest`. */
export interface OrderItemRequest {
  cashewTypeId: number;
  quantityKg: number;
  pricePerKg?: number;
}

/** Mirrors `com.cashew.order.CustomerOrderRequest`. */
export interface CustomerOrderRequest {
  customerId: number;
  orderDate: string;
  notes?: string;
  status?: OrderStatus;
  items: OrderItemRequest[];
}

/** Mirrors `com.cashew.order.CustomerOrderUpdateRequest`. */
export interface CustomerOrderUpdateRequest {
  notes?: string;
  status?: OrderStatus;
}
