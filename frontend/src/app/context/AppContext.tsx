import React, { createContext, useContext, useState, ReactNode, useEffect } from 'react';
import { Room, Booking, User } from '../../types';
import { toast } from 'sonner';
import { api } from '../../services/api';

interface AppContextType {
  user: User | null;
  rooms: Room[];
  bookings: Booking[];
  login: (email: string, password: string, role: 'user' | 'admin') => Promise<boolean>;
  register: (name: string, email: string, password: string) => Promise<boolean>;
  logout: () => void;
  addBooking: (booking: Omit<Booking, 'id'>) => Promise<void>;
  cancelBooking: (bookingId: string) => Promise<void>;
  addRoom: (room: Omit<Room, 'id'>) => Promise<void>;
  updateRoom: (roomId: string, room: Partial<Room>) => Promise<void>;
  deleteRoom: (roomId: string) => Promise<void>;
  updateBookingStatus: (bookingId: string, status: Booking['status']) => Promise<void>;
  applyBonuses: (amount: number) => void;
  addBonuses: (amount: number) => void;
  addBonusesFromClicks: (clicks: number) => void;
  isTimeSlotAvailable: (roomId: string, date: string, startTime: string, endTime: string) => boolean;
}

const AppContext = createContext<AppContextType | undefined>(undefined);
const USER_STORAGE_KEY = 'karaoke_user';

export const AppProvider: React.FC<{ children: ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(() => {
    const saved = localStorage.getItem(USER_STORAGE_KEY);
    return saved ? JSON.parse(saved) : null;
  });

  const [rooms, setRooms] = useState<Room[]>([]);
  const [bookings, setBookings] = useState<Booking[]>([]);

  const loadRooms = async () => {
    const roomsFromBackend = await api.getRooms();
    setRooms(roomsFromBackend);
  };

  const loadBookings = async (currentUser: User) => {
    const result = currentUser.role === 'admin'
      ? await api.getAllBookings()
      : await api.getBookingsByUser(currentUser.id);
    setBookings(result);
  };

  useEffect(() => {
    loadRooms().catch(() => toast.error('Не удалось загрузить залы из Java-бэкенда'));
  }, []);

  useEffect(() => {
    if (user) {
      localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(user));
      loadBookings(user).catch(() => toast.error('Не удалось загрузить бронирования из Java-бэкенда'));
    } else {
      localStorage.removeItem(USER_STORAGE_KEY);
      setBookings([]);
    }
  }, [user]);

  const toMinutes = (time: string): number => {
    const [hours, minutes] = time.split(':').map(Number);
    return hours * 60 + minutes;
  };

  const isTimeSlotAvailable = (
    roomId: string,
    date: string,
    startTime: string,
    endTime: string
  ): boolean => {
    const activeBookings = bookings.filter(booking =>
      booking.roomId === roomId &&
      booking.date === date &&
      booking.status !== 'cancelled'
    );

    const newStart = toMinutes(startTime);
    const newEnd = toMinutes(endTime);

    for (const booking of activeBookings) {
      const bookedStart = toMinutes(booking.time);
      const bookedEnd = bookedStart + booking.duration * 60;
      if (newStart < bookedEnd && newEnd > bookedStart) {
        return false;
      }
    }
    return true;
  };

  const login = async (email: string, password: string, role: 'user' | 'admin'): Promise<boolean> => {
    try {
      const foundUser = await api.login(email, password, role);
      setUser(foundUser);
      return true;
    } catch {
      return false;
    }
  };

  const register = async (name: string, email: string, password: string): Promise<boolean> => {
    try {
      const createdUser = await api.register(name, email, password);
      setUser(createdUser);
      return true;
    } catch {
      return false;
    }
  };

  const logout = () => {
    setUser(null);
  };

  const addBooking = async (booking: Omit<Booking, 'id'>) => {
    const savedBooking = await api.createBooking(booking);
    setBookings(prev => [...prev, savedBooking]);

    const bonusAmount = Math.floor(savedBooking.totalPrice * 0.05);
    addBonuses(bonusAmount);
  };

  const cancelBooking = async (bookingId: string) => {
    if (!user) return;
    await api.cancelBooking(bookingId);
    setBookings(prev => prev.map(b =>
      b.id === bookingId ? { ...b, status: 'cancelled' as const } : b
    ));
  };

  const addRoom = async (room: Omit<Room, 'id'>) => {
    if (!user) return;
    const savedRoom = await api.createRoom(room);
    setRooms(prev => [...prev, savedRoom]);
  };

  const updateRoom = async (roomId: string, roomData: Partial<Room>) => {
    if (!user) return;
    const savedRoom = await api.updateRoom(roomId, roomData);
    setRooms(prev => prev.map(r =>
      r.id === roomId ? savedRoom : r
    ));
  };

  const deleteRoom = async (roomId: string) => {
    if (!user) return;
    await api.deleteRoom(roomId);
    setRooms(prev => prev.filter(r => r.id !== roomId));
  };

  const updateBookingStatus = async (bookingId: string, status: Booking['status']) => {
    if (!user) return;
    const savedBooking = await api.updateBookingStatus(bookingId, status);
    setBookings(prev => prev.map(b =>
      b.id === bookingId ? savedBooking : b
    ));
  };

  const applyBonuses = (amount: number) => {
    if (user) {
      setUser(prev => prev ? { ...prev, bonusPoints: prev.bonusPoints - amount } : null);
    }
  };

  const addBonuses = (amount: number) => {
    if (user) {
      setUser(prev => prev ? { ...prev, bonusPoints: prev.bonusPoints + amount } : null);
    }
  };

  const addBonusesFromClicks = (clicks: number) => {
    if (user && clicks > 0 && clicks % 25 === 0) {
      const bonusAmount = 10;
      addBonuses(bonusAmount);
      toast.success(`🎉 Вам начислено ${bonusAmount} бонусов за ${clicks} нажатий на логотип!`);
    }
  };

  return (
    <AppContext.Provider value={{
      user,
      rooms,
      bookings,
      login,
      register,
      logout,
      addBooking,
      cancelBooking,
      addRoom,
      updateRoom,
      deleteRoom,
      updateBookingStatus,
      applyBonuses,
      addBonuses,
      addBonusesFromClicks,
      isTimeSlotAvailable,
    }}>
      {children}
    </AppContext.Provider>
  );
};

export const useApp = () => {
  const context = useContext(AppContext);
  if (!context) {
    throw new Error('useApp must be used within AppProvider');
  }
  return context;
};
