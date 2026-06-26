import axios from 'axios';
import { Booking, Room, User } from '../types';

const API_BASE = 'http://localhost:8080/api';
const USER_STORAGE_KEY = 'karaoke_user';

axios.interceptors.request.use((config) => {
  const savedUser = localStorage.getItem(USER_STORAGE_KEY);
  if (savedUser) {
    const token = JSON.parse(savedUser).token;
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
});

const roomImages: Record<string, string> = {
  'Зал Loft': '/src/assets/images/room-loft.jpg',
  'VIP Гомер': '/src/assets/images/room-vip.jpg',
  'Pop Room': '/src/assets/images/room-pop.jpg',
  'Rock Hall': '/src/assets/images/room-rock.jpg',
};

const toFrontRole = (role: string): User['role'] => role === 'ADMIN' ? 'admin' : 'user';
const toBackRole = (role: User['role']) => role === 'admin' ? 'ADMIN' : 'USER';
const toFrontStatus = (status: string): Booking['status'] => status.toLowerCase() as Booking['status'];
const toBackStatus = (status: Booking['status']) => status.toUpperCase();

const parseEquipment = (value?: string) => {
  const parts = (value || '').split(';').map(part => part.trim());
  return {
    sound: parts[0] || 'Караоке-система',
    screen: parts[1] || 'Экран',
    microphones: Number((parts[2] || '').match(/\d+/)?.[0] || 2),
    area: Number((parts[3] || '').match(/\d+/)?.[0] || 25),
  };
};

const equipmentToString = (room: Partial<Room>) => {
  const equipment = room.equipment;
  if (!equipment) return '';
  return `${equipment.sound}; ${equipment.screen}; ${equipment.microphones} микрофона; ${equipment.area} м2`;
};

const toRoom = (dto: any): Room => ({
  id: String(dto.id),
  name: dto.name,
  capacity: dto.capacity,
  features: dto.features ? String(dto.features).split(',').map((item: string) => item.trim()) : [],
  price: dto.pricePerHour,
  deposit: dto.deposit,
  rating: Number(dto.rating || 0),
  description: dto.description || '',
  equipment: parseEquipment(dto.equipment),
  images: [],
  image: roomImages[dto.name],
});

const toRoomDto = (room: Partial<Room>) => ({
  name: room.name,
  capacity: room.capacity,
  features: room.features?.join(', '),
  pricePerHour: room.price,
  deposit: room.deposit,
  rating: room.rating ?? 0,
  description: room.description,
  equipment: equipmentToString(room),
});

const toBooking = (dto: any): Booking => ({
  id: String(dto.id),
  roomId: String(dto.roomId),
  userId: String(dto.userId),
  date: dto.bookingDate,
  time: String(dto.startTime).slice(0, 5),
  duration: dto.durationHours,
  guests: dto.guests,
  status: toFrontStatus(dto.status),
  totalPrice: dto.totalPrice,
  specialRequests: dto.specialRequests,
});

const toUser = (dto: any): User => ({
  id: String(dto.id),
  email: dto.email,
  name: dto.name,
  role: toFrontRole(dto.role),
  bonusPoints: dto.bonusPoints,
  token: dto.token,
});

export const api = {
  async getRooms() {
    const response = await axios.get(`${API_BASE}/rooms`);
    return response.data.map(toRoom);
  },

  async getRoom(id: string) {
    const response = await axios.get(`${API_BASE}/rooms/${id}`);
    return toRoom(response.data);
  },

  async createRoom(room: Omit<Room, 'id'>) {
    const response = await axios.post(`${API_BASE}/rooms`, toRoomDto(room));
    return toRoom(response.data);
  },

  async updateRoom(roomId: string, room: Partial<Room>) {
    const response = await axios.put(`${API_BASE}/rooms/${roomId}`, toRoomDto(room));
    return toRoom(response.data);
  },

  async deleteRoom(roomId: string) {
    await axios.delete(`${API_BASE}/rooms/${roomId}`);
  },

  async login(email: string, password: string, role: User['role']) {
    const response = await axios.post(`${API_BASE}/auth/login`, {
      email,
      password,
      role: toBackRole(role),
    });
    return toUser(response.data);
  },

  async register(name: string, email: string, password: string) {
    const response = await axios.post(`${API_BASE}/auth/register`, {
      name,
      email,
      password,
      role: 'USER',
    });
    return toUser(response.data);
  },

  async getBookingsByUser(userId: string) {
    const response = await axios.get(`${API_BASE}/bookings/user/${userId}`);
    return response.data.map(toBooking);
  },

  async getAllBookings() {
    const response = await axios.get(`${API_BASE}/bookings`);
    return response.data.map(toBooking);
  },

  async getRoomBookings(roomId: string, date: string) {
    const response = await axios.get(`${API_BASE}/rooms/${roomId}/bookings`, {
      params: { date },
    });
    return response.data.map(toBooking);
  },

  async createBooking(data: Omit<Booking, 'id' | 'status' | 'totalPrice'>) {
    const response = await axios.post(`${API_BASE}/bookings`, {
      roomId: Number(data.roomId),
      bookingDate: data.date,
      startTime: data.time,
      durationHours: data.duration,
      guests: data.guests,
      specialRequests: data.specialRequests,
    });
    return toBooking(response.data);
  },

  async cancelBooking(bookingId: string) {
    await axios.delete(`${API_BASE}/bookings/${bookingId}`);
  },

  async updateBookingStatus(bookingId: string, status: Booking['status']) {
    const response = await axios.patch(`${API_BASE}/bookings/${bookingId}/status`, null, {
      params: { status: toBackStatus(status) },
    });
    return toBooking(response.data);
  },
};
