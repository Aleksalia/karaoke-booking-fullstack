

export interface Room {
  id: string;
  name: string;
  capacity: number;
  features: string[];
  price: number;
  deposit: number;
  rating: number;
  description: string;
  equipment: {
    sound: string;
    screen: string;
    microphones: number;
    area: number;
  };
  images: string[];
}

export interface Booking {
  id: string;
  roomId: string;
  userId: string;
  date: string;
  time: string;
  duration: number;
  guests: number;
  status: 'pending' | 'confirmed' | 'completed' | 'cancelled';
  totalPrice: number;
  specialRequests?: string;
}

export interface User {
  id: string;
  email: string;
  name: string;
  role: 'user' | 'admin';
  bonusPoints: number;
  token: string;
}


export interface Review {
  id: string;
  userId: string;
  userName: string;
  avatar: string;
  rating: number;
  comment: string;
  date: string;
}
