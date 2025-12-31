#include <iostream>
#include <vector>
#include <thread>
#include <winsock2.h>
#include <ws2tcpip.h>
#include <algorithm>
#include <fstream>

#define BUFFER_SIZE 1024
#define HISTORY 3

using namespace std;

bool keepRun;
vector<SOCKET> clients;
ofstream file;
int PORT = 8849;
int his_index=0;
char history[HISTORY][BUFFER_SIZE];

void ServerMessage(string msg) {
    for (SOCKET client : clients) {
        send(client, msg.c_str(), msg.length(), 0);
    }
}

void threadFunc() {
    string cmd;
    bool okk=true;
    while(keepRun){
        cout << "command>";
        getline(cin,cmd);
        if(cmd=="cls")
            system("cls");
        else if(cmd=="exit")
            break;
        else
            ServerMessage(cmd+"\n");
    }
    ServerMessage("* * * WARNING * * *\n");
    ServerMessage("Server shutdown in 10s.\n\n");
    Sleep(10000);
    keepRun=false;
    return;
}

void threadAlive() {
    while(keepRun){
        try{Sleep(60000);}catch(const exception& e){cerr << e.what() << endl;}
        ServerMessage("null\n");
    }
    return;
}

void BroadcastMessage(const char* msg) {
    if(!keepRun||msg=="null") return;
    for (SOCKET client : clients) {
        send(client, msg, strlen(msg), 0);
    }
}

void BroadcastHistory(SOCKET client){
    /*
    int j=his_index;
    const char* str = "[history message max 3]\n";
    send(client, str, strlen(str), 0);
    for(int i=0; i<HISTORY; ++i){
        if(strlen(history[j])>0){
            send(client, history[j], strlen(history[j]), 0);
        }else break;
        j=(j+1)%HISTORY;
    }*/
    int j=his_index;
    char str[BUFFER_SIZE] = "[history message max 3]\n";
    for(int i=0; i<HISTORY; ++i){
        if(strlen(history[j])>0){
            strncat(str, history[j], sizeof(str)-strlen(history[j])-1);
        };
        j=(j+1)%HISTORY;
    }
    send(client, str, strlen(str), 0);
}

void updateHistory(const char* msg){
    strcpy(history[his_index], msg);
    his_index=(his_index+1)%HISTORY;
}

int entry() {
    WSADATA wsaData;
    SOCKET serverSocket, clientSocket;
    sockaddr_in serverAddr, clientAddr;
    int addrLen = sizeof(clientAddr);
    char buffer[BUFFER_SIZE];
    keepRun = true;

    string str_p="8849";
    cout<<"PORT(8849)£º";
    getline(cin,str_p);
    try{PORT = stoi(str_p);}catch(exception e){}

    file.open(to_string(PORT)+".txt",ios::app);
    SetConsoleTitleA(to_string(PORT).c_str());

    if (WSAStartup(MAKEWORD(2, 2), &wsaData) != 0) {
        cerr << "WSAStartup failed" << endl;
        return 1;
    }

    if ((serverSocket = socket(AF_INET, SOCK_STREAM, 0)) == INVALID_SOCKET) {
        cerr << "Socket creation failed" << endl;
        WSACleanup();
        return 1;
    }

    serverAddr.sin_family = AF_INET;
    serverAddr.sin_addr.s_addr = INADDR_ANY;
    serverAddr.sin_port = htons(PORT);

    if (bind(serverSocket, (sockaddr*)&serverAddr, sizeof(serverAddr)) == SOCKET_ERROR) {
        cerr << "Bind failed" << endl;
        closesocket(serverSocket);
        WSACleanup();
        return 1;
    }

    if (listen(serverSocket, SOMAXCONN) == SOCKET_ERROR) {
        cerr << "Listen failed" << endl;
        closesocket(serverSocket);
        WSACleanup();
        return 1;
    }

    cout << "Server started on port " << PORT << endl;

    if(!file.is_open()){
        cerr << "unable to open log file" << endl;
        return 1;
    }

    thread t1(threadFunc);
    thread t2(threadAlive);
    t1.detach();
    t2.detach();

    while (keepRun) {
        if ((clientSocket = accept(serverSocket, (sockaddr*)&clientAddr, &addrLen)) == INVALID_SOCKET) {
            file << "Accept failed" << endl;
            continue;
        }

        clients.push_back(clientSocket);
        file << "client connected. Total clients: " << clients.size() << endl;
        
        thread([clientSocket]() {
            char buffer[BUFFER_SIZE];
            int bytesReceived;
            sockaddr_in remote{};
            int len = sizeof(remote);
            getpeername(clientSocket, (sockaddr*)&remote, &len);
            file << "Remote IP: " << inet_ntoa(remote.sin_addr) << endl;
            string welcome = "user in£º"+ to_string(clients.size()) + "\n";
            bool flag_passcode = false;

            bytesReceived = recv(clientSocket, buffer, BUFFER_SIZE-1, 0);
            if(bytesReceived>0 && bytesReceived<BUFFER_SIZE){
                buffer[bytesReceived] = '\0';
                if(strncmp(buffer, "Welcome", 7) == 0) {
                    flag_passcode = true;
                    BroadcastHistory(clientSocket);
                    welcome = welcome + buffer;
                    BroadcastMessage(welcome.c_str());
                    file << "Received:" << string(buffer);
                }
            }
            if(!flag_passcode){
                file << "ilegal user" << endl;
                file << "Received:" << buffer;
            }

            while (flag_passcode && keepRun && (bytesReceived = recv(clientSocket, buffer, BUFFER_SIZE, 0)) > 0) {
                buffer[bytesReceived] = '\0';
                BroadcastMessage(buffer);
                if (strncmp(buffer,"null",4) != 0){
                    updateHistory(buffer);
                    file << "Received:" << buffer;
                }
            }

            auto it = find(clients.begin(), clients.end(), clientSocket);
            if (it != clients.end()) {
                clients.erase(it);
            }
            closesocket(clientSocket);
            file << "Client disconnected. Total clients: " << clients.size() << endl;
            file << "Remote IP: " << inet_ntoa(remote.sin_addr) << endl;
            welcome = "people out£º"+ to_string(clients.size()) + "\n";
            if(flag_passcode)
                BroadcastMessage(welcome.c_str());
        }).detach();
    }

    file.close();
    closesocket(serverSocket);
    WSACleanup();
    return 0;
}

int main(){
    int ret = -1;
    for(int i=0; i<HISTORY; ++i){
        strcpy(history[i], "\0");
    }
    try{
        ret = entry();
    }catch(const exception& e){
        cerr << e.what() << endl;
    }
    cout << "error£º" << ret << endl;
    system("pause");
}