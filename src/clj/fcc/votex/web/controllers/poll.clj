(ns fcc.votex.web.controllers.poll
  (:require [fcc.votex.web.pages.layout :as layout]))

(defn new [request]
  (layout/render request "new-poll.html"))