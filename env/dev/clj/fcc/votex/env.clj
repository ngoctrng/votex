(ns fcc.votex.env
  (:require
    [clojure.tools.logging :as log]
    [fcc.votex.dev-middleware :refer [wrap-dev]]))

(def defaults
  {:init       (fn []
                 (log/info "\n-=[votex starting using the development or test profile]=-"))
   :start      (fn []
                 (log/info "\n-=[votex started successfully using the development or test profile]=-"))
   :stop       (fn []
                 (log/info "\n-=[votex has shut down successfully]=-"))
   :middleware wrap-dev
   :opts       {:profile       :dev}})
