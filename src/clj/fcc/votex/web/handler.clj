(ns fcc.votex.web.handler
  (:require
    [fcc.votex.web.middleware.core :as middleware]
    [integrant.core :as ig]
    [ring.util.response :refer [content-type]]
    [reitit.ring :as ring]))

(defmethod ig/init-key :handler/ring
  [_ {:keys [router] :as opts}]
  (ring/ring-handler
   (router)
    (ring/routes
     ;; Handle trailing slash in routes - add it + redirect to it
     ;; https://github.com/metosin/reitit/blob/master/doc/ring/slash_handler.md
     (ring/redirect-trailing-slash-handler)
     (ring/create-resource-handler {:path "/"})
     (ring/create-default-handler
      {:not-found
       (constantly (-> {:status 404, :body "Page not found"}
                       (content-type "text/plain")))
       :method-not-allowed
       (constantly (-> {:status 405, :body "Not allowed"}
                       (content-type "text/plain")))
       :not-acceptable
       (constantly (-> {:status 406, :body "Not acceptable"}
                       (content-type "text/plain")))}))
    {:middleware [(middleware/wrap-base opts)]}))

(defmethod ig/init-key :router/routes
  [_ {:keys [routes]}]
  (mapv (fn [route]
          (if (fn? route)
            (route)
            route))
        routes))

(defmethod ig/init-key :router/core
  [_ {:keys [routes env] :as opts}]
  (if (= env :dev)
    #(ring/router ["" opts routes])
    (constantly (ring/router ["" opts routes]))))
