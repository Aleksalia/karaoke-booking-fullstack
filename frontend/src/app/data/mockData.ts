export interface Review {
  id: string;
  userId: string;
  userName: string;
  avatar: string;
  rating: number;
  comment: string;
  date: string;
}

// Эти данные не связаны с БД: это просто статичный текст для главной страницы.
export const mockReviews: Review[] = [
  {
    id: '1',
    userId: '1',
    userName: 'Анна Петрова',
    avatar: 'AP',
    rating: 5,
    comment: 'Отличное место! Отмечали день рождения, всё было на высшем уровне. Звук потрясающий!',
    date: '2024-03-15'
  },
  {
    id: '2',
    userId: '2',
    userName: 'Дмитрий Иванов',
    avatar: 'ДИ',
    rating: 5,
    comment: 'Супер атмосфера, профессиональное оборудование. Обязательно вернёмся!',
    date: '2024-03-10'
  },
  {
    id: '3',
    userId: '3',
    userName: 'Мария Сидорова',
    avatar: 'МС',
    rating: 4,
    comment: 'Прекрасный вечер провели с друзьями. Единственный минус - хотелось бы больше песен в каталоге.',
    date: '2024-03-05'
  }
];

export const benefits = [
  {
    icon: 'Shield',
    title: 'Полная шумоизоляция',
    description: 'Профессиональная звукоизоляция в каждом зале'
  },
  {
    icon: 'Utensils',
    title: 'Своя еда и напитки',
    description: 'Приносите что угодно без доплат'
  },
  {
    icon: 'Gamepad2',
    title: 'PS5 в каждом зале',
    description: 'Играйте в перерывах между песнями'
  },
  {
    icon: 'Mic2',
    title: 'Профессиональный звук',
    description: 'Оборудование премиум-класса от ведущих брендов'
  }
];

export const promotions = [
  {
    title: 'Без депозита по будням',
    description: 'Бронируйте с понедельника по четверг без депозита',
    discount: '0₽ депозит'
  },
  {
    title: 'Скидка 20% на меню',
    description: 'При бронировании от 3 часов',
    discount: '-20%'
  },
  {
    title: 'Подарок именинникам',
    description: 'Торт и шампанское в подарок',
    discount: 'Подарок'
  }
];
