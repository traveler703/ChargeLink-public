/**
 * @author https://github.com/zxwk1998/vue-admin-better （不想保留author可删除）
 * @description router全局配置，如有必要可分文件抽离，其中asyncRoutes只有在intelligence模式下才会用到，vip文档中已提供路由的基础图标与小清新图标的配置方案，请仔细阅读
 */

import { createRouter, createWebHashHistory } from "vue-router";
import Layout from "@/layouts/index.vue";
import EmptyLayout from "@/layouts/EmptyLayout.vue";
import { publicPath } from "@/config";

export const constantRoutes = [
  {
    path: "/login",
    component: () => import("@/views/login/index.vue"),
    hidden: true,
  },
  {
    path: "/register",
    component: () => import("@/views/register/index.vue"),
    hidden: true,
  },
  {
    path: "/401",
    name: "401",
    component: () => import("@/views/401.vue"),
    hidden: true,
  },
  {
    path: "/404",
    name: "404",
    component: () => import("@/views/404.vue"),
    hidden: true,
  },
];

export const asyncRoutes = [
  {
    path: "/",
    component: Layout,
    redirect: "/index",
    children: [
      {
        path: "index",
        name: "Index",
        component: () => import("@/views/index/index.vue"),
        meta: {
          title: "首页",
          icon: "home",
          affix: true,
        },
      },
    ],
  },

  // 新增：与首页同级的示例页面
  {
    path: "/user",
    component: Layout,
    redirect: "noRedirect",
    children: [
      {
        path: "index",
        name: "user",
        component: () => import("@/views/user/index.vue"),
        meta: {
          title: "用户与订单管理",
          icon: "user",
        },
      },
    ],
  },
  {
    path: "/equipment-management",
    component: Layout,
    redirect: "noRedirect",
    name: "equipment-management",
    alwaysShow: true,
    meta: { title: "设备管理", icon: " table", defaultOpen: true },
    children: [
      {
        path: "chargePos",
        name: "chargePos",
        component: () => import("@/views/equipment/StationList.vue"),
        meta: {
          title: "站点管理",
          permissions: ["admin"],
        },
      },
      {
        path: "chargingPiles",
        name: "chargingPiles",
        component: () => import("@/views/equipment/ChargingPiles.vue"),
        meta: {
          title: "充电桩管理",
          permissions: ["admin"],
        },
      },
      {
        path: "batterySwapCabinets",
        name: "batterySwapCabinets",
        component: () => import("@/views/equipment/BatterySwapCabinets.vue"),
        meta: {
          title: "换电柜管理",
          permissions: ["admin"],
        },
      },
    ],
  },
  {
    path: "/battery-management",
    component: Layout,
    redirect: "noRedirect",
    name: "battery-management",
    alwaysShow: true,
    meta: { title: "电池管理", icon: "tablet", defaultOpen: true },
    children: [
      {
        path: "batteryInfo",
        name: "batteryInfo",
        component: () => import("@/views/BatteryManagement/Battery.vue"),
        meta: {
          title: "电池管理",
          permissions: ["admin"],
        },
      },
      {
        path: "batteryStorage",
        name: "batteryStorage",
        component: () => import("@/views/BatteryManagement/BatteryStorageRecord.vue"),
        meta: {
          title: "电池存放记录管理",
          permissions: ["admin"],
        },
      },
      {
        path: "batteryDeployment",
        name: "batteryDeployment",
        component: () => import("@/views/BatteryManagement/BatteryDeploymentRecord.vue"),
        meta: {
          title: "电池部署记录管理",
          permissions: ["admin"],
        },
      },
      {
        path: "batteryType",
        name: "batteryType",
        component: () => import("@/views/BatteryManagement/BatteryType.vue"),
        meta: {
          title: "电池类型管理",
          permissions: ["admin"],
        },
      }


    ],
  },
  {
    path: "/work-management",
    component: Layout,
    redirect: "noRedirect",
    name: "work-management",
    alwaysShow: true,
    meta: { title: "运维管理", icon: "server", defaultOpen: true },
    children: [
      {
        path: "ordermanagement",
        name: "ordermanagement",
        component: () => import("@/views/WorkManagement/OrderManagement.vue"),
        meta: {
          title: "工单管理",
          permissions: ["admin"],
        },
      },
      {
        path: "worktrack",
        name: "worktrack",
        component: () => import("@/views/WorkManagement/WorkTrack.vue"),
        meta: {
          title: "运维人员管理",
          permissions: ["admin"],
        },
      },
      {
        path: "feedback",
        name: "feedback",
        component: () => import("@/views/WorkManagement/Feedback.vue"),
        meta: {
          title: "用户问题反馈",
          permissions: ["admin"],
        },
      }


    ],
  },
  {
    path: "/finance-management",
    component: Layout,
    redirect: "noRedirect",
    name: "finance-management",
    alwaysShow: true,
    meta: { title: "财务管理", icon: "store", defaultOpen: true },
    children: [
      {
        path: "priceManagement",
        name: "priceManagement",
        component: () => import("@/views/finance/index.vue"),
        meta: {
          title: "区域充电定价管理",
          permissions: ["admin"],
        },
      },
      {
        path: "packageManagement",
        name: "packageManagement",
        component: () => import("@/views/finance/package-management.vue"),
        meta: {
          title: "套餐管理",
          permissions: ["admin"],
        },
      }


    ],
  },
  {
    path: "/data-analysis",
    component: Layout,
    redirect: "noRedirect",
    name: "data-analysis",
    alwaysShow: true,
    meta: { title: "数据分析", icon: "chart-line", defaultOpen: true },
    children: [
      {
        path: "station",
        name: "stationAnalysis",
        component: () => import("@/views/DataAnalysis/StationAnalysis.vue"),
        meta: {
          title: "站点分析",
          permissions: ["admin"],
        },
      }
    ],
  },
  {
    path: "/:pathMatch(.*)*",
    redirect: "/404",
    hidden: true,
  },
];

const router = createRouter({
  history: createWebHashHistory(publicPath),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    } else {
      return { top: 0 };
    }
  },
});

export function resetRouter() {
  // 注意：所有动态路由路由必须带有name属性，否则可能会不能完全重置干净
  try {
    router.getRoutes().forEach((route) => {
      const { name } = route;
      if (name && name !== "Login") {
        router.hasRoute(name) && router.removeRoute(name);
      }
    });
  } catch (error) {
    // 强制刷新浏览器，不要用这种方式
    window.location.reload();
  }
}

export default router;
