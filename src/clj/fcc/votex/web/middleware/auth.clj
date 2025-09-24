(ns fcc.votex.web.middleware.auth
  (:require
   [buddy.auth.backends.session :as session]
   [buddy.auth :as auth]
   [buddy.auth.accessrules :as accessrules]
   [buddy.auth.middleware :as auth-middleware]
   [fcc.votex.db.account :as accountdb]
   [ring.util.response :refer [redirect]]))

(defn on-error [_request _response]
  (redirect "/login"))

(defn wrap-restricted [handler]
  (accessrules/restrict handler {:handler auth/authenticated?
                                 :on-error on-error}))

(defn load-user
  [db]
  (fn [{:keys [user-id]}]
    (if-let [user (accountdb/get-user-by-id db user-id)]
      user
      nil)))

(defn wrap-auth
  [{:keys [db] :as _opts}]
  (fn [handler]
    (let [backend (session/session-backend {:authfn (load-user db)})]
      (-> handler
          (auth-middleware/wrap-authentication backend)
          (auth-middleware/wrap-authorization backend)))))

;; (defn wrap-auth [handler]
;;   (let [backend (session/session-backend)]
;;     (-> handler
;;         (auth-middleware/wrap-authentication backend)
;;         (auth-middleware/wrap-authorization backend))))
