/**
 *  Peplink SMS
 *
 *  Copyright 2026 
 *
 *  Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 *  in compliance with the License. You may obtain a copy of the License at:
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software distributed under the License is distributed
 *  on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License
 *  for the specific language governing permissions and limitations under the License.
 *
 */

preferences {
    section("URI Data") {
        input "ip", "text", title: "Peplink local IP", required: true,defaultValue: "192.168.50.1"
        input "user", "text", title: "User", required: true,defaultValue: "admin"
        input "pass", "password", title: "Password", required: true,defaultValue: "admin"
        input "connId", "text", title: "Conexion Id", required: true,defaultValue: "2"
        input "mobile", "text", title: "Mobile Number Destination", required: true,defaultValue: "+10000000000"
    }
}
    
metadata {
	definition (name: "Peplink SMS Notifications", namespace: "mujica", author: "ule") {
		capability "Polling"
        capability "Notification"
    }

	simulator {
    
    }

	tiles {
      
	}
}

def initialize() {
   log.info "updated()"
    //GetCookie()
}

def updated() {
   initialize()
}

// handle commands
def poll() {
    //GetCookie()
    SendSMS(settings.mobile,"Hello world")
}

void deviceNotification(message){
    SendSMS(settings.mobile,message)
}

def SendSMS(address,content) {
    log.debug "SendSMS($address,$content)"
    GetCookie()
    Map<String> data = [
        	"connId": settings.connId,
        	"address": address,
            "content": content
    ]
     def params = [
        uri: "http://${settings.ip}/api/cmd.sms.sendMessage",
        contentType: "application/json",
		requestContentType: "application/x-www-form-urlencoded",
        headers: ["Cookie": state.cookies],
        body: data
    ]
    log.debug params
    try {
        httpPost(params) { resp ->
            log.debug "response data: ${resp.data}"
        }
    } catch (e) {
        log.debug "something went wrong : $e"
    }
}


def GetCookie() {   
	log.debug "GetCookie()"
    Map<String> data = [
            "username": settings.user,
			"password": settings.pass
    ]
     def params = [
        uri: "http://${settings.ip}/api/login",
        contentType: "application/json",
		requestContentType: "application/x-www-form-urlencoded",
        body: data
    ]
    log.debug params
    try {
        httpPost(params) { resp ->
            log.debug "response data: ${resp.data}"
            log.debug "response headers: ${resp?.getAllHeaders()}"
            resp.getHeaders('Set-cookie').each {
                log.debug "response resp: ${it.value}"
            	state.cookies =  it.value
            }
        }
    } catch (e) {
        log.debug "something went wrong in GetCookie(): $e"
    }
}

