"use strict";const e=require("./request.js");exports.login=function(r){return e.post("/api/user/login",r)},exports.updateUserInfo=function(r){return e.put("/api/user/info",r)};
