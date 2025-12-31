#include <iostream>
#include <vector>
#include <thread>
#include <winsock2.h>
#include <ws2tcpip.h>
#include <algorithm>
#include <fstream>

#define BUFFER_SIZE 1024

using namespace std;

bool keepRun;
vector<SOCKET> clients;
ofstream file;
int PORT = 8848;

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
    ServerMessage("shutdown!!!\n");
    keepRun=false;
    return;
}

void threadAlive() {
    while(keepRun){
        try{Sleep(120000);}catch(const exception& e){cerr << e.what() << endl;}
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

int entry() {
    WSADATA wsaData;
    SOCKET serverSocket, clientSocket;
    sockaddr_in serverAddr, clientAddr;
    int addrLen = sizeof(clientAddr);
    char buffer[BUFFER_SIZE];
    keepRun = true;

    string str_p="8848";
    cout<<"PORT(8848)£º";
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
        cerr << "unable to open file" << endl;
        return 1;
    }

    thread t1(threadFunc);
    thread t2(threadAlive);
    t1.detach();
    t2.detach();

    while (keepRun) {
        if ((clientSocket = accept(serverSocket, (sockaddr*)&clientAddr, &addrLen)) == INVALID_SOCKET) {
            cerr << "Accept failed" << endl;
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
            string welcome = "someone in£º"+ to_string(clients.size()) + "\n";
            bool flag_passcode = false;

            bytesReceived = recv(clientSocket, buffer, BUFFER_SIZE-1, 0);
            if(bytesReceived>0 && bytesReceived<BUFFER_SIZE){
                buffer[bytesReceived] = '\0';
                string str_buff(buffer);
                if(strncmp(buffer, "Welcome", 7)==0 || str_buff.find(' ')==string::npos) {
                    flag_passcode = true;
                    welcome = welcome;
                    BroadcastMessage(welcome.c_str());
                    BroadcastMessage(buffer);
                    file << "Received:" << str_buff;
                }
            }
            if(!flag_passcode){
                file << "suspect" << endl;
                file << "Received:" << buffer;
            }

            while (flag_passcode && keepRun && (bytesReceived = recv(clientSocket, buffer, BUFFER_SIZE, 0)) > 0) {
                buffer[bytesReceived] = '\0';
                BroadcastMessage(buffer);
                if (strncmp(buffer,"null",4) != 0)
                    file << "Received:" << buffer;
            }

            auto it = find(clients.begin(), clients.end(), clientSocket);
            if (it != clients.end()) {
                clients.erase(it);
            }
            closesocket(clientSocket);
            file << "Client disconnected. Total clients: " << clients.size() << endl;
            file << "Remote IP: " << inet_ntoa(remote.sin_addr) << endl;
            welcome = "someone out£º"+ to_string(clients.size()) + "\n";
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
    try{
        ret = entry();
    }catch(const exception& e){
        cerr << e.what() << endl;
    }
    cerr << "error£º" << ret << endl;
    system("pause");
}