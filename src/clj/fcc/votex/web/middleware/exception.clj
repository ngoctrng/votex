(ns fcc.votex.web.middleware.exception
  (:require
   [clojure.tools.logging :as log]
   [reitit.ring.middleware.exception :as exception]
   [fcc.votex.web.pages.layout :as layout]))

(defn handler [message status exception _request]
  (when (>= status 500)
    ;; You can optionally use this to report error to an external service
    (log/error exception))
  (log/info status message)
  (layout/error-page
   {:status  status
    :title   message
    :message "Something went wrong! Please try again later."}))

(def wrap-exception
  (exception/create-exception-middleware
    (merge
      exception/default-handlers
      {:system.exception/internal     (partial handler "internal" 500)
       :system.exception/business     (partial handler "bad request" 400)
       :system.exception/not-found    (partial handler "not found" 404)
       :system.exception/unauthorized (partial handler "unauthorized" 401)
       :system.exception/forbidden    (partial handler "forbidden" 403)

       ;; override the default handler
       ::exception/default            (partial handler "internal" 500)

       ;; print stack-traces for all exceptions
       ::exception/wrap               (fn [handler e request]
                                        (handler e request))})))
