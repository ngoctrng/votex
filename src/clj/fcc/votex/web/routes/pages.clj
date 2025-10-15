(ns fcc.votex.web.routes.pages
  (:require
   [fcc.votex.web.middleware.exception :as exception]
   [fcc.votex.web.pages.layout :as layout]
   [integrant.core :as ig]
   [reitit.ring.middleware.muuntaja :as muuntaja]
   [reitit.ring.middleware.parameters :as parameters]
   [ring.middleware.anti-forgery :refer [wrap-anti-forgery]]
   [fcc.votex.web.middleware.auth :as auth]
   [fcc.votex.web.controllers.session :as s]
   [fcc.votex.web.controllers.poll :as p]))

(defn wrap-page-defaults []
  (let [error-page (layout/error-page
                     {:status 403
                      :title "Invalid anti-forgery token"})]
    #(wrap-anti-forgery % {:error-response error-page})))

(defn home [request]
  (layout/render request "home.html"))

;; Routes
(defn page-routes [opts]
  [["/" {:get home}]
   ["/login" {:get s/login-view
              :post (s/login opts)}]
   ["/signup" {:get s/signup-view
               :post (s/signup opts)}]
   ["/logout" {:get s/logout}]
   ["/polls" {:middleware [auth/wrap-restricted]}
    ["/new" {:get p/new}]
    ["/view/:id" {:get (p/view opts)}]
    ["/create" {:post (p/create opts)}]
    ["/vote/:id" {:post (p/vote opts)}]]])

(defn route-data
  [opts]
  {:middleware 
   [;; authentication
    (auth/wrap-auth opts)
    ;; Default middleware for pages
    (wrap-page-defaults)
    ;; query-params & form-params
    parameters/parameters-middleware
    ;; encoding response body
    muuntaja/format-response-middleware
    ;; exception handling
    exception/wrap-exception]})

(derive :reitit.routes/pages :reitit/routes)

(defmethod ig/init-key :reitit.routes/pages
  [_ {:keys [base-path]
      :or   {base-path ""}
      :as   opts}]
  (layout/init-selmer! opts)
  (fn [] [base-path (route-data opts) (page-routes opts)]))

