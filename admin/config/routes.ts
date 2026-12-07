export default [
  {
    path: '/user',
    layout: false,
    routes: [
      {
        name: 'login',
        path: '/user/login',
        component: './user/Login',
      },
      {
        component: './404',
      },
    ],
  },
  {
    name: 'list.table-list',
    icon: 'tags',
    path: '/list',
    component: './TableList',
  },
  {
    name: 'Banner Manage',
    icon: 'mac-command',
    path: '/banner',
    component: './Banner',
  },
  {
    name: 'list.category-list',
    icon: 'table',
    path: '/category',
    component: './Category',
  },
  {
    name: 'list.users-list',
    icon: 'user',
    path: '/users',
    component: './Users',
  },
  {
    name: 'list.stores-list',
    icon: 'shop',
    path: '/stores',
    component: './Stores',
  },
  {
    name: 'list.brand-list',
    icon: 'mac-command',
    path: '/brand',
    component: './Brand',
  },
  {
    name: 'Order View',
    icon: 'reconciliation',
    path: '/order',
    component: './Order',
  },
  {
    name: 'coupon View',
    icon: 'barcode',
    path: '/Coupon',
    component: './Coupon',
  },
  {
    name: 'Permissions View',
    icon: 'safety-certificate',
    path: '/Permissions',
    component: './Permissions',
  },
  {
    path: '/',
    redirect: '/list',
  },
  {
    component: './404',
  },
];
